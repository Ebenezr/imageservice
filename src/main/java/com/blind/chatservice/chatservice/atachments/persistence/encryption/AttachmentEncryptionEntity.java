package com.blind.chatservice.chatservice.atachments.persistence.encryption;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("attachment_encryption")
public class AttachmentEncryptionEntity {

    @Id
    private Long id;

    private String attachmentId;

    private String encryptedDek;

    private String iv;

    private String algorithm;

    private LocalDateTime createdAt;
}