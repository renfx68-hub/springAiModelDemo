package com.example.aiterminal.controller;

import com.example.aiterminal.dto.CryptoDtos;
import com.example.aiterminal.service.CryptoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 密码学实验室接口：对称加密、非对称加密、哈希、口令存储、签名与密钥交换。 */
@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final CryptoService cryptoService;

    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @PostMapping("/symmetric/encrypt")
    public CryptoService.SymmetricResult symmetricEncrypt(@Valid @RequestBody CryptoDtos.SymmetricEncryptRequest request) {
        return cryptoService.symmetricEncrypt(request.algorithm(), request.plaintext(), request.password());
    }

    @PostMapping("/symmetric/decrypt")
    public CryptoService.SymmetricPlainResult symmetricDecrypt(@Valid @RequestBody CryptoDtos.SymmetricDecryptRequest request) {
        return cryptoService.symmetricDecrypt(request.algorithm(), request.ciphertext(), request.password(), request.iv());
    }

    @PostMapping("/hash")
    public CryptoService.HashResult hash(@Valid @RequestBody CryptoDtos.HashRequest request) {
        return cryptoService.hash(request.text(), request.algorithm(), request.key());
    }

    @PostMapping("/kdf/pbkdf2")
    public CryptoService.KdfResult pbkdf2(@Valid @RequestBody CryptoDtos.KdfRequest request) {
        return cryptoService.pbkdf2(request.password(), request.salt(), request.iterations());
    }

    @PostMapping("/password/hash")
    public CryptoService.PasswordHashResult bcryptHash(@Valid @RequestBody CryptoDtos.PasswordHashRequest request) {
        return cryptoService.bcryptHash(request.password());
    }

    @PostMapping("/password/verify")
    public CryptoService.PasswordVerifyResult bcryptVerify(@Valid @RequestBody CryptoDtos.PasswordVerifyRequest request) {
        return cryptoService.bcryptVerify(request.password(), request.hash());
    }

    @PostMapping("/asymmetric/keys")
    public CryptoService.KeyPairResult generateKeys(@Valid @RequestBody CryptoDtos.KeyPairRequest request) {
        return cryptoService.generateKeys(request.algorithm());
    }

    @PostMapping("/asymmetric/rsa/encrypt")
    public CryptoService.RsaCipherResult rsaEncrypt(@Valid @RequestBody CryptoDtos.RsaEncryptRequest request) {
        return cryptoService.rsaEncrypt(request.plaintext(), request.publicKey());
    }

    @PostMapping("/asymmetric/rsa/decrypt")
    public CryptoService.RsaPlainResult rsaDecrypt(@Valid @RequestBody CryptoDtos.RsaDecryptRequest request) {
        return cryptoService.rsaDecrypt(request.ciphertext(), request.privateKey());
    }

    @PostMapping("/asymmetric/sign")
    public CryptoService.SignatureResult sign(@Valid @RequestBody CryptoDtos.SignRequest request) {
        return cryptoService.sign(request.algorithm(), request.message(), request.privateKey());
    }

    @PostMapping("/asymmetric/verify")
    public CryptoService.VerifyResult verify(@Valid @RequestBody CryptoDtos.VerifyRequest request) {
        return cryptoService.verify(request.algorithm(), request.message(), request.signature(), request.publicKey());
    }

    @PostMapping("/exchange/ecdh")
    public CryptoService.EcdhResult ecdh() {
        return cryptoService.ecdhDemo();
    }

    @PostMapping("/encode")
    public CryptoService.EncodeResult encode(@Valid @RequestBody CryptoDtos.EncodeRequest request) {
        return cryptoService.encode(request.input(), request.format(), request.direction());
    }
}
