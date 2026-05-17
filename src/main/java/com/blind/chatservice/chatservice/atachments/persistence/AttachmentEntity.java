package com.blind.chatservice.chatservice.atachments.persistence;


import com.blind.chatservice.chatservice.atachments.domain.AttachmentStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("attachments")
public class AttachmentEntity {

    @Id
    private Long id;

    private String attachmentId;

    private String originalFilename;

    private String thumbnailObjectKey;

    private String optimizedObjectKey;

    private String mimeType;

    private Long fileSize;

    private AttachmentStatus status;

    private LocalDateTime createdAt;

    private String originalObjectKey;
}