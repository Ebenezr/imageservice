package com.blind.chatservice.chatservice.atachments.encryption.model;

public record EncryptedFiles(
        String encryptedThumbnailPath,
        String encryptedOptimizedPath,
        EncryptionMetadata metadata
) {
}