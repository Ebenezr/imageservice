package com.blind.chatservice.chatservice.atachments.processing.model;

public record ProcessingRequest(

        String attachmentId,

        String originalObjectKey
) {
}