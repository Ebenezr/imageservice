package com.blind.chatservice.chatservice.atachments.encryption.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class KeyManagementService {

    private static final String ALGORITHM =
            "AES";

    private final MasterKeyProvider
            masterKeyProvider;

    public SecretKey generateDataKey() {

        try {

            KeyGenerator generator =
                    KeyGenerator.getInstance(
                            ALGORITHM
                    );

            generator.init(256);

            return generator.generateKey();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to generate DEK",
                    e
            );
        }
    }

    public String encryptDataKey(
            SecretKey dataKey
    ) {

        try {

            SecretKey masterKey =
                    masterKeyProvider
                            .loadMasterKey();

            Cipher cipher =
                    Cipher.getInstance(
                            ALGORITHM
                    );

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    masterKey
            );

            byte[] encrypted =
                    cipher.doFinal(
                            dataKey.getEncoded()
                    );

            return Base64.getEncoder()
                    .encodeToString(encrypted);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to encrypt DEK",
                    e
            );
        }
    }

    public SecretKey decryptDataKey(
            String encryptedKey
    ) {

        try {

            SecretKey masterKey =
                    masterKeyProvider
                            .loadMasterKey();

            Cipher cipher =
                    Cipher.getInstance(
                            ALGORITHM
                    );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    masterKey
            );

            byte[] decoded =
                    Base64.getDecoder()
                            .decode(encryptedKey);

            byte[] decrypted =
                    cipher.doFinal(decoded);

            return new SecretKeySpec(
                    decrypted,
                    ALGORITHM
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to decrypt DEK",
                    e
            );
        }
    }
}