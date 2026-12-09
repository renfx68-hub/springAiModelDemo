package com.example.aiterminal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.aiterminal.exception.ApiException;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class CryptoServiceTest {

    private final CryptoService crypto = new CryptoService();

    @Test
    void sha256MatchesKnownVector() {
        CryptoService.HashResult result = crypto.hash("abc", "SHA-256", null);
        assertThat(result.digestHex())
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        assertThat(result.bits()).isEqualTo(256);
    }

    @Test
    void aesGcmRoundTripDetectsTampering() {
        CryptoService.SymmetricResult encrypted = crypto.symmetricEncrypt("AES-GCM", "晚上八点，老地方见。", "passphrase-123");
        assertThat(encrypted.ciphertext()).isNotBlank();
        assertThat(encrypted.iv()).isNotBlank();

        CryptoService.SymmetricPlainResult decrypted = crypto.symmetricDecrypt(
                "AES-GCM", encrypted.ciphertext(), "passphrase-123", encrypted.iv());
        assertThat(decrypted.plaintext()).isEqualTo("晚上八点，老地方见。");

        byte[] bytes = Base64.getDecoder().decode(encrypted.ciphertext());
        bytes[0] ^= 0x01;
        String tampered = Base64.getEncoder().encodeToString(bytes);
        assertThatThrownBy(() -> crypto.symmetricDecrypt("AES-GCM", tampered, "passphrase-123", encrypted.iv()))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("认证失败");
    }

    @Test
    void aesCbcWrongPasswordFails() {
        CryptoService.SymmetricResult encrypted = crypto.symmetricEncrypt("AES-CBC", "secret", "right");
        assertThatThrownBy(() -> crypto.symmetricDecrypt("AES-CBC", encrypted.ciphertext(), "wrong", encrypted.iv()))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void chacha20RoundTripWorks() {
        CryptoService.SymmetricResult encrypted = crypto.symmetricEncrypt("ChaCha20-Poly1305", "stream cipher", "pw");
        CryptoService.SymmetricPlainResult decrypted = crypto.symmetricDecrypt(
                "ChaCha20-Poly1305", encrypted.ciphertext(), "pw", encrypted.iv());
        assertThat(decrypted.plaintext()).isEqualTo("stream cipher");
    }

    @Test
    void rsaEncryptDecryptAndSignature() {
        CryptoService.KeyPairResult keys = crypto.generateKeys("RSA");
        String message = "转账 100 元给 Bob";

        CryptoService.RsaCipherResult cipher = crypto.rsaEncrypt(message, keys.publicKey());
        assertThat(crypto.rsaDecrypt(cipher.ciphertext(), keys.privateKey()).plaintext()).isEqualTo(message);

        CryptoService.SignatureResult signature = crypto.sign("RSA", message, keys.privateKey());
        assertThat(crypto.verify("RSA", message, signature.signature(), keys.publicKey()).valid()).isTrue();
        assertThat(crypto.verify("RSA", message + "！", signature.signature(), keys.publicKey()).valid()).isFalse();
    }

    @Test
    void ecdsaSignatureVerifies() {
        CryptoService.KeyPairResult keys = crypto.generateKeys("EC");
        CryptoService.SignatureResult signature = crypto.sign("ECDSA", "hello", keys.privateKey());
        assertThat(crypto.verify("ECDSA", "hello", signature.signature(), keys.publicKey()).valid()).isTrue();
    }

    @Test
    void ecdhBothSidesDeriveSameSecret() {
        CryptoService.EcdhResult result = crypto.ecdhDemo();
        assertThat(result.equal()).isTrue();
        assertThat(result.aliceSharedSecretHex()).isEqualTo(result.bobSharedSecretHex());
        assertThat(result.derivedAesKeyHex()).hasSize(64);
    }

    @Test
    void pbkdf2IsDeterministicWithSameSalt() {
        CryptoService.KdfResult first = crypto.pbkdf2("correct horse", "00112233445566778899aabbccddeeff", 20_000);
        CryptoService.KdfResult second = crypto.pbkdf2("correct horse", first.saltHex(), 20_000);
        assertThat(second.hashHex()).isEqualTo(first.hashHex());
    }

    @Test
    void bcryptHashAndVerify() {
        CryptoService.PasswordHashResult hashed = crypto.bcryptHash("s3cret-password");
        assertThat(crypto.bcryptVerify("s3cret-password", hashed.hash()).match()).isTrue();
        assertThat(crypto.bcryptVerify("wrong-password", hashed.hash()).match()).isFalse();
    }

    @Test
    void encodingRoundTrip() {
        String base64 = crypto.encode("辣条", "BASE64", "ENCODE").output();
        assertThat(crypto.encode(base64, "BASE64", "DECODE").output()).isEqualTo("辣条");
        String hex = crypto.encode("abc", "HEX", "ENCODE").output();
        assertThat(hex).isEqualTo("616263");
        assertThat(crypto.encode(hex, "HEX", "DECODE").output()).isEqualTo("abc");
    }
}
