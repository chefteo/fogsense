package com.fogsense.registry.security;

import org.apache.kafka.common.errors.IllegalSaslStateException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;

import java.util.Base64;

@Component
public class TokenCipher {
    
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private final SecureRandom secureRandom = new SecureRandom();
    private final SecretKey secretKey;

        public TokenCipher(
        @Value("${registry.security.encryption-key}")
        String encodedKey) {

        byte[] keyBytes =
            Base64.getDecoder().decode(encodedKey);

        if (keyBytes.length != 32) {

            throw new IllegalArgumentException(
                "Encryption key must be 256 bits"
            );
        }
        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String token) {

        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec =
                new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);

            byte[] ciphertext =
                cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));

            ByteBuffer byteBuffer =
                ByteBuffer.allocate(iv.length + ciphertext.length);
            byteBuffer.put(iv);
            byteBuffer.put(ciphertext);

            return Base64.getEncoder().encodeToString(
                byteBuffer.array()
            );

        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Error encrypting token", e);
        }
    }

    public String decrypt(String encryptedToken) {

        try{
            byte[] combined = Base64.getDecoder().decode(encryptedToken);

            if (combined.length <IV_LENGTH) {
                throw new IllegalArgumentException(
                    "Invalid encrypted token"
                );
            }
            ByteBuffer byteBuffer = ByteBuffer.wrap(combined);
            byte[] iv = new byte[IV_LENGTH];
            byteBuffer.get(iv);
            byte[] encrypted = new byte[byteBuffer.remaining()];
            byteBuffer.get(encrypted);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE , secretKey , new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException exception){
            throw new IllegalSaslStateException(
                "Token decryption failed", exception
            );
        }
    }
}
