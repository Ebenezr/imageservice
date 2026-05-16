package com.blind.chatservice.chatservice.atachments.encryption.model;

public record EncryptionMetadata(
        String encryptedDek,
        String iv,
        String algorithm
) {
}