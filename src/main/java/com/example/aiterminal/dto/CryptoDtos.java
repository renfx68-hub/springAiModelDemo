package com.example.aiterminal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 密码学实验室的请求体。所有字段都在服务端做长度限制，密钥/密文只用于本次运算，不落库。 */
public final class CryptoDtos {

    private CryptoDtos() {
    }

    public record SymmetricEncryptRequest(
            @NotBlank @Size(max = 40) String algorithm,
            @NotBlank @Size(max = 4096) String plaintext,
            @NotBlank @Size(max = 200) String password) {
    }

    public record SymmetricDecryptRequest(
            @NotBlank @Size(max = 40) String algorithm,
            @NotBlank @Size(max = 32_000) String ciphertext,
            @NotBlank @Size(max = 200) String password,
            @Size(max = 200) String iv) {
    }

    public record HashRequest(
            @NotBlank @Size(max = 8192) String text,
            @NotBlank @Size(max = 40) String algorithm,
            @Size(max = 200) String key) {
    }

    public record KdfRequest(
            @NotBlank @Size(max = 200) String password,
            @Size(max = 200) String salt,
            Integer iterations) {
    }

    public record PasswordHashRequest(@NotBlank @Size(max = 200) String password) {
    }

    public record PasswordVerifyRequest(
            @NotBlank @Size(max = 200) String password,
            @NotBlank @Size(max = 200) String hash) {
    }

    public record KeyPairRequest(@NotBlank @Size(max = 20) String algorithm) {
    }

    public record RsaEncryptRequest(
            @NotBlank @Size(max = 300) String plaintext,
            @NotBlank @Size(max = 4000) String publicKey) {
    }

    public record RsaDecryptRequest(
            @NotBlank @Size(max = 32_000) String ciphertext,
            @NotBlank @Size(max = 8000) String privateKey) {
    }

    public record SignRequest(
            @NotBlank @Size(max = 20) String algorithm,
            @NotBlank @Size(max = 8192) String message,
            @NotBlank @Size(max = 8000) String privateKey) {
    }

    public record VerifyRequest(
            @NotBlank @Size(max = 20) String algorithm,
            @NotBlank @Size(max = 8192) String message,
            @NotBlank @Size(max = 16_000) String signature,
            @NotBlank @Size(max = 4000) String publicKey) {
    }

    public record EncodeRequest(
            @NotBlank @Size(max = 32_000) String input,
            @NotBlank @Size(max = 20) String format,
            @NotBlank @Size(max = 20) String direction) {
    }
}
