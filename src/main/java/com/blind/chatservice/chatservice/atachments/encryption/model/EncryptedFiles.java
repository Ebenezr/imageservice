package com.blind.chatservice.chatservice.atachments.encryption.model;

public record EncryptedFiles(
        String encryptedThumbnailObjectKey,

        String encryptedOptimizedObjectKey,

        EncryptionMetadata metadata
) {
}