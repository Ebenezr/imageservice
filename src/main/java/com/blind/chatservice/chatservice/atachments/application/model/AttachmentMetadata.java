package com.blind.chatservice.chatservice.atachments.application.model;

public record AttachmentMetadata(

        String attachmentId,

        String originalFilename,

        String mimeType,

        Long fileSize
) {
}