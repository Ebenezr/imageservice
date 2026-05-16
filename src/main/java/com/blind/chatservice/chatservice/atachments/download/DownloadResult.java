package com.blind.chatservice.chatservice.atachments.download;

import com.blind.chatservice.chatservice.atachments.persistence.AttachmentEntity;

import java.io.InputStream;

public record DownloadResult(

        AttachmentEntity attachment,

        InputStream stream
) {
}