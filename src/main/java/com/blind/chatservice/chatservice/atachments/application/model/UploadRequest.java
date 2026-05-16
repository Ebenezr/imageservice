package com.blind.chatservice.chatservice.atachments.application.model;

public record UploadRequest(
        AttachmentMetadata metadata,

        String tempFilePath
) {
}