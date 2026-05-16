package com.blind.chatservice.chatservice.atachments.application.model;

public record UploadRequest(
        String fileName,
        String tempFilePath
) {
}