package com.blind.chatservice.chatservice.atachments.encryption;


import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.UUID;

@Slf4j
@Service
public class FileEncryptionService {

    private static final String ALGORITHM =
            "AES/GCM/NoPadding";

    private static final int GCM_TAG_LENGTH = 128;

    @Value("${app.upload.encrypted-dir}")
    private String encryptedDir;

    public EncryptedFiles encrypt(
            ProcessedImages images
    ) {

        try {

            Path encryptedPath =
                    Path.of(encryptedDir);

            Files.createDirectories(
                    encryptedPath
            );

            String baseName =
                    UUID.randomUUID().toString();

            Path encryptedThumb =
                    encryptedPath.resolve(
                            baseName + "-thumb.enc"
                    );

            Path encryptedOptimized =
                    encryptedPath.resolve(
                            baseName + "-optimized.enc"
                    );

            SecretKey key =
                    generateKey();

            encryptFile(
                    images.thumbnailPath(),
                    encryptedThumb,
                    key
            );

            encryptFile(
                    images.optimizedPath(),
                    encryptedOptimized,
                    key
            );

            return new EncryptedFiles(
                    encryptedThumb.toString(),
                    encryptedOptimized.toString()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Encryption failed",
                    e
            );
        }
    }

    private void encryptFile(
            String inputFile,
            Path outputFile,
            SecretKey key
    ) throws Exception {

        byte[] iv = new byte[12];

        SecureRandom random =
                new SecureRandom();

        random.nextBytes(iv);

        Cipher cipher =
                Cipher.getInstance(ALGORITHM);

        cipher.init(
                Cipher.ENCRYPT_MODE,
                key,
                new GCMParameterSpec(
                        GCM_TAG_LENGTH,
                        iv
                )
        );

        try (
                FileInputStream fis =
                        new FileInputStream(
                                inputFile
                        );

                FileOutputStream fos =
                        new FileOutputStream(
                                outputFile.toFile()
                        )
        ) {

            fos.write(iv);

            byte[] inputBytes =
                    fis.readAllBytes();

            byte[] encryptedBytes =
                    cipher.doFinal(inputBytes);

            fos.write(encryptedBytes);
        }

        log.info(
                "Encrypted file: {}",
                outputFile
        );
    }

    private SecretKey generateKey()
            throws Exception {

        KeyGenerator generator =
                KeyGenerator.getInstance("AES");

        generator.init(256);

        return generator.generateKey();
    }
}