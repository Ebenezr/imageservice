package com.blind.chatservice.chatservice.atachments.encryption.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Component
public class MasterKeyProvider {

    @Value("${app.encryption.master-key}")
    private String masterKey;

    public SecretKey loadMasterKey() {

        byte[] keyBytes =
                masterKey.getBytes(
                        StandardCharsets.UTF_8
                );

        return new SecretKeySpec(
                keyBytes,
                "AES"
        );
    }
}