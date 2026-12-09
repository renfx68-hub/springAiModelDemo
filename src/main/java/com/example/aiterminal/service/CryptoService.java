package com.example.aiterminal.service;

import com.example.aiterminal.exception.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import javax.crypto.AEADBadTagException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 密码学实验室的运算实现，只依赖 JDK 自带的 JCA 提供者。
 * 目的是教学演示：密钥由口令派生并回显、允许选择已被淘汰的算法，真实系统请使用封装好的库。
 */
@Service
public class CryptoService {

    private static final Base64.Encoder B64 = Base64.getEncoder();
    private static final HexFormat HEX = HexFormat.of();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_BYTES = 1_000_000;

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(10);

    private record SymmetricSpec(String transformation, String keyAlgorithm, int keyBytes, int ivBytes, String note) {
    }

    private static final Map<String, SymmetricSpec> SYMMETRIC = Map.of(
            "AES-GCM", new SymmetricSpec("AES/GCM/NoPadding", "AES", 32, 12,
                    "推荐：认证加密（AEAD），同时保证机密性与完整性；IV 必须随机且不可复用。"),
            "AES-CBC", new SymmetricSpec("AES/CBC/PKCS5Padding", "AES", 32, 16,
                    "仅加密，不防篡改；实际系统需配合 HMAC，或直接改用 GCM。"),
            "AES-ECB", new SymmetricSpec("AES/ECB/PKCS5Padding", "AES", 32, 0,
                    "不要使用：相同明文块会得到相同密文块，会泄露数据模式。仅作教学对比。"),
            "CHACHA20-POLY1305", new SymmetricSpec("ChaCha20-Poly1305", "ChaCha20", 32, 12,
                    "现代 AEAD 流密码，无 AES 硬件加速时性能更好，移动端常用。"),
            "DES-CBC", new SymmetricSpec("DES/CBC/PKCS5Padding", "DES", 8, 8,
                    "已淘汰：56 位密钥可被暴力破解，仅用于理解历史。"),
            "3DES-CBC", new SymmetricSpec("DESede/CBC/PKCS5Padding", "DESede", 24, 8,
                    "已不推荐：块长仅 64 位，逐步退出历史舞台。")
    );

    private static final OAEPParameterSpec OAEP_SHA256 = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    public record SymmetricResult(String algorithm, String ciphertext, String iv, String keyHex, int keyBits, String note) {
    }

    public record SymmetricPlainResult(String algorithm, String plaintext, String note) {
    }

    public record HashResult(String algorithm, String digestHex, int bits, String note) {
    }

    public record KdfResult(String algorithm, String saltHex, String hashHex, int iterations, String note) {
    }

    public record PasswordHashResult(String algorithm, String hash, String note) {
    }

    public record PasswordVerifyResult(boolean match) {
    }

    public record KeyPairResult(String algorithm, String publicKey, String privateKey, String note) {
    }

    public record RsaCipherResult(String ciphertext) {
    }

    public record RsaPlainResult(String plaintext) {
    }

    public record SignatureResult(String algorithm, String signature) {
    }

    public record VerifyResult(boolean valid) {
    }

    public record EcdhResult(String alicePublicKey, String bobPublicKey, String aliceSharedSecretHex,
                             String bobSharedSecretHex, boolean equal, String derivedAesKeyHex, String note) {
    }

    public record EncodeResult(String output, String note) {
    }

    public SymmetricResult symmetricEncrypt(String algorithm, String plaintext, String password) {
        String name = normalize(algorithm);
        SymmetricSpec spec = SYMMETRIC.get(name);
        if (spec == null) {
            throw bad("不支持的对称算法：" + algorithm);
        }
        byte[] keyBytes = deriveKey(password, spec.keyBytes());
        byte[] iv = spec.ivBytes() == 0 ? new byte[0] : randomBytes(spec.ivBytes());
        try {
            Cipher cipher = Cipher.getInstance(spec.transformation());
            SecretKey key = new SecretKeySpec(keyBytes, spec.keyAlgorithm());
            if (spec.ivBytes() == 0) {
                cipher.init(Cipher.ENCRYPT_MODE, key);
            } else if ("AES-GCM".equals(name)) {
                cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            } else {
                cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            }
            byte[] out = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return new SymmetricResult(name, B64.encodeToString(out), iv.length == 0 ? "" : B64.encodeToString(iv),
                    HEX.formatHex(keyBytes), spec.keyBytes() * 8, spec.note());
        } catch (GeneralSecurityException e) {
            throw bad("加密失败：" + e.getMessage());
        }
    }

    public SymmetricPlainResult symmetricDecrypt(String algorithm, String ciphertext, String password, String ivBase64) {
        String name = normalize(algorithm);
        SymmetricSpec spec = SYMMETRIC.get(name);
        if (spec == null) {
            throw bad("不支持的对称算法：" + algorithm);
        }
        byte[] data = decodeBase64(ciphertext, "密文");
        if (data.length > MAX_BYTES) {
            throw bad("密文过大");
        }
        byte[] iv = null;
        if (spec.ivBytes() > 0) {
            if (ivBase64 == null || ivBase64.isBlank()) {
                throw bad("该算法需要 IV / Nonce");
            }
            iv = decodeBase64(ivBase64, "IV");
            if (iv.length != spec.ivBytes()) {
                throw bad("IV 长度应为 " + spec.ivBytes() + " 字节");
            }
        }
        byte[] keyBytes = deriveKey(password, spec.keyBytes());
        try {
            Cipher cipher = Cipher.getInstance(spec.transformation());
            SecretKey key = new SecretKeySpec(keyBytes, spec.keyAlgorithm());
            if (spec.ivBytes() == 0) {
                cipher.init(Cipher.DECRYPT_MODE, key);
            } else if ("AES-GCM".equals(name)) {
                cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            } else {
                cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            }
            byte[] out = cipher.doFinal(data);
            return new SymmetricPlainResult(name, new String(out, StandardCharsets.UTF_8), spec.note());
        } catch (AEADBadTagException e) {
            throw bad("认证失败：密文被篡改，或口令 / IV 不匹配（AEAD 的完整性校验生效了）");
        } catch (BadPaddingException e) {
            throw bad("解密失败：口令或 IV 不对，或密文不完整");
        } catch (GeneralSecurityException e) {
            throw bad("解密失败：" + e.getMessage());
        }
    }

    public HashResult hash(String text, String algorithm, String key) {
        String name = canonicalHash(algorithm);
        if (text.getBytes(StandardCharsets.UTF_8).length > 64 * 1024) {
            throw bad("文本过长");
        }
        try {
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            if ("HMAC-SHA256".equals(name)) {
                if (key == null || key.isBlank()) {
                    throw bad("HMAC 需要提供密钥");
                }
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
                return new HashResult(name, HEX.formatHex(mac.doFinal(bytes)), 256,
                        "带密钥的完整性校验：不知道密钥就无法伪造摘要，能防篡改。");
            }
            String jca = switch (name) {
                case "MD5" -> "MD5";
                case "SHA-1" -> "SHA-1";
                case "SHA-256" -> "SHA-256";
                case "SHA-512" -> "SHA-512";
                default -> throw bad("不支持的哈希算法：" + algorithm);
            };
            byte[] digest = MessageDigest.getInstance(jca).digest(bytes);
            String note = switch (name) {
                case "MD5" -> "已不安全：存在实用碰撞攻击，只能用于非安全场景（如缓存键）。";
                case "SHA-1" -> "已不安全：碰撞已被公开演示，不要再用于签名或证书。";
                case "SHA-512" -> "安全：用于需要更长摘要或 64 位平台优化的场景。";
                default -> "安全：最常用的一般用途摘要算法。";
            };
            return new HashResult(name, HEX.formatHex(digest), digest.length * 8, note);
        } catch (GeneralSecurityException e) {
            throw bad("哈希失败：" + e.getMessage());
        }
    }

    public KdfResult pbkdf2(String password, String saltHex, Integer iterations) {
        int iter = iterations == null ? 120_000 : Math.max(10_000, Math.min(iterations, 600_000));
        byte[] salt = saltHex == null || saltHex.isBlank() ? randomBytes(16) : decodeHex(saltHex, "salt");
        if (salt.length < 8) {
            throw bad("salt 至少需要 8 字节（16 个十六进制字符）");
        }
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iter, 256);
        try {
            byte[] dk = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return new KdfResult("PBKDF2-HMAC-SHA256", HEX.formatHex(salt), HEX.formatHex(dk), iter,
                    "验证口令时用相同 salt 与迭代次数重新计算再比对；迭代次数越高越慢，也越难被爆破。");
        } catch (GeneralSecurityException e) {
            throw bad("密钥派生失败：" + e.getMessage());
        } finally {
            spec.clearPassword();
        }
    }

    public PasswordHashResult bcryptHash(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw bad("BCrypt 只处理前 72 字节，请缩短口令");
        }
        return new PasswordHashResult("BCrypt", bcrypt.encode(password),
                "自带随机盐，单次计算约百毫秒；数据库只存这个哈希，永不存明文。");
    }

    public PasswordVerifyResult bcryptVerify(String password, String hash) {
        boolean match;
        try {
            match = bcrypt.matches(password, hash);
        } catch (IllegalArgumentException e) {
            throw bad("哈希格式不正确");
        }
        return new PasswordVerifyResult(match);
    }

    public KeyPairResult generateKeys(String algorithm) {
        String name = normalize(algorithm);
        try {
            KeyPair pair;
            String note;
            if ("RSA".equals(name)) {
                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                pair = generator.generateKeyPair();
                note = "RSA-2048：加密必须用 OAEP 填充；密钥位数越大越安全，但越慢。";
            } else if ("EC".equals(name) || "ECDSA".equals(name)) {
                KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
                generator.initialize(new ECGenParameterSpec("secp256r1"));
                pair = generator.generateKeyPair();
                note = "EC P-256：256 位密钥即可达到约 128 位安全强度，签名短、速度快。";
            } else {
                throw bad("不支持的密钥类型：" + algorithm);
            }
            return new KeyPairResult(name, B64.encodeToString(pair.getPublic().getEncoded()),
                    B64.encodeToString(pair.getPrivate().getEncoded()), note + " 公钥为 X.509、私钥为 PKCS#8 的 Base64 DER。");
        } catch (GeneralSecurityException e) {
            throw bad("生成密钥失败：" + e.getMessage());
        }
    }

    public RsaCipherResult rsaEncrypt(String plaintext, String publicKeyBase64) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, parsePublicKey(publicKeyBase64, "RSA"), OAEP_SHA256);
            return new RsaCipherResult(B64.encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8))));
        } catch (GeneralSecurityException e) {
            if (e instanceof javax.crypto.IllegalBlockSizeException) {
                throw bad("明文过长：RSA-2048 + OAEP(SHA-256) 最多约 190 字节，实际系统会用混合加密（RSA 加密随机对称密钥）。");
            }
            throw bad("RSA 加密失败：" + e.getMessage());
        }
    }

    public RsaPlainResult rsaDecrypt(String ciphertextBase64, String privateKeyBase64) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.DECRYPT_MODE, parsePrivateKey(privateKeyBase64, "RSA"), OAEP_SHA256);
            byte[] out = cipher.doFinal(decodeBase64(ciphertextBase64, "密文"));
            return new RsaPlainResult(new String(out, StandardCharsets.UTF_8));
        } catch (BadPaddingException e) {
            throw bad("RSA 解密失败：私钥不匹配，或密文已损坏");
        } catch (GeneralSecurityException e) {
            throw bad("RSA 解密失败：" + e.getMessage());
        }
    }

    public SignatureResult sign(String algorithm, String message, String privateKeyBase64) {
        String name = normalize(algorithm);
        String signatureAlgorithm = "RSA".equals(name) ? "SHA256withRSA"
                : ("ECDSA".equals(name) || "EC".equals(name)) ? "SHA256withECDSA" : null;
        if (signatureAlgorithm == null) {
            throw bad("不支持的签名算法：" + algorithm);
        }
        try {
            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initSign(parsePrivateKey(privateKeyBase64, "RSA".equals(name) ? "RSA" : "EC"));
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return new SignatureResult(signatureAlgorithm, B64.encodeToString(signature.sign()));
        } catch (GeneralSecurityException e) {
            throw bad("签名失败：" + e.getMessage());
        }
    }

    public VerifyResult verify(String algorithm, String message, String signatureBase64, String publicKeyBase64) {
        String name = normalize(algorithm);
        String signatureAlgorithm = "RSA".equals(name) ? "SHA256withRSA"
                : ("ECDSA".equals(name) || "EC".equals(name)) ? "SHA256withECDSA" : null;
        if (signatureAlgorithm == null) {
            throw bad("不支持的签名算法：" + algorithm);
        }
        try {
            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initVerify(parsePublicKey(publicKeyBase64, "RSA".equals(name) ? "RSA" : "EC"));
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return new VerifyResult(signature.verify(decodeBase64(signatureBase64, "签名")));
        } catch (java.security.SignatureException e) {
            return new VerifyResult(false);
        } catch (GeneralSecurityException e) {
            throw bad("验签失败：" + e.getMessage());
        }
    }

    public EcdhResult ecdhDemo() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            KeyPair alice = generator.generateKeyPair();
            KeyPair bob = generator.generateKeyPair();

            KeyAgreement aliceAgreement = KeyAgreement.getInstance("ECDH");
            aliceAgreement.init(alice.getPrivate());
            aliceAgreement.doPhase(bob.getPublic(), true);
            byte[] aliceSecret = aliceAgreement.generateSecret();

            KeyAgreement bobAgreement = KeyAgreement.getInstance("ECDH");
            bobAgreement.init(bob.getPrivate());
            bobAgreement.doPhase(alice.getPublic(), true);
            byte[] bobSecret = bobAgreement.generateSecret();

            byte[] derived = MessageDigest.getInstance("SHA-256").digest(aliceSecret);
            return new EcdhResult(
                    B64.encodeToString(alice.getPublic().getEncoded()),
                    B64.encodeToString(bob.getPublic().getEncoded()),
                    HEX.formatHex(aliceSecret),
                    HEX.formatHex(bobSecret),
                    Arrays.equals(aliceSecret, bobSecret),
                    HEX.formatHex(Arrays.copyOf(derived, 32)),
                    "ECDH 只负责协商共享秘密；实际使用时还要经过 KDF，并认证对方的公钥以防中间人攻击。");
        } catch (GeneralSecurityException e) {
            throw bad("ECDH 演示失败：" + e.getMessage());
        }
    }

    public EncodeResult encode(String input, String format, String direction) {
        String fmt = normalize(format);
        boolean decode = "DECODE".equals(normalize(direction));
        if (!fmt.equals("BASE64") && !fmt.equals("HEX")) {
            throw bad("不支持的编码格式：" + format);
        }
        if (!decode && input.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw bad("输入过大");
        }
        try {
            if (fmt.equals("BASE64")) {
                if (decode) {
                    return new EncodeResult(new String(decodeBase64(input, "Base64 文本"), StandardCharsets.UTF_8),
                            "Base64 只是把字节映射成可打印字符，不含任何密钥，任何人都能还原。");
                }
                return new EncodeResult(B64.encodeToString(input.getBytes(StandardCharsets.UTF_8)),
                        "Base64 是可逆编码，不是加密，不能用来保护秘密。");
            }
            if (decode) {
                return new EncodeResult(new String(decodeHex(input, "十六进制文本"), StandardCharsets.UTF_8),
                        "Hex 同样是可逆编码，常用于展示密钥和摘要。");
            }
            return new EncodeResult(HEX.formatHex(input.getBytes(StandardCharsets.UTF_8)),
                    "Hex 把每个字节写成两个字符，长度是原始字节的两倍。");
        } catch (IllegalArgumentException e) {
            throw bad("解码失败：" + (e.getMessage() == null ? "内容不是合法的 " + fmt : e.getMessage()));
        }
    }

    private static byte[] deriveKey(String password, int length) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return Arrays.copyOf(digest, length);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    private static PublicKey parsePublicKey(String base64, String algorithm) throws GeneralSecurityException {
        byte[] der = decodeBase64(base64, "公钥");
        return KeyFactory.getInstance(algorithm).generatePublic(new X509EncodedKeySpec(der));
    }

    private static PrivateKey parsePrivateKey(String base64, String algorithm) throws GeneralSecurityException {
        byte[] der = decodeBase64(base64, "私钥");
        return KeyFactory.getInstance(algorithm).generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    private static byte[] decodeBase64(String value, String label) {
        try {
            return Base64.getDecoder().decode(value.replaceAll("\\s", ""));
        } catch (IllegalArgumentException e) {
            throw bad(label + "不是合法的 Base64");
        }
    }

    private static byte[] decodeHex(String value, String label) {
        try {
            return HEX.parseHex(value.replaceAll("\\s", ""));
        } catch (IllegalArgumentException e) {
            throw bad(label + "不是合法的十六进制");
        }
    }

    private static String canonicalHash(String algorithm) {
        return switch (normalize(algorithm)) {
            case "SHA1" -> "SHA-1";
            case "SHA256" -> "SHA-256";
            case "SHA512" -> "SHA-512";
            case "HMACSHA256", "HMAC-SHA-256" -> "HMAC-SHA256";
            default -> normalize(algorithm);
        };
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
