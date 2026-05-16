package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.AttachmentPersistenceService;
import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.domain.AttachmentStatus;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptionMetadata;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentEntity;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentRepository;
import com.blind.chatservice.chatservice.atachments.persistence.encryption.AttachmentEncryptionEntity;
import com.blind.chatservice.chatservice.atachments.persistence.encryption.AttachmentEncryptionRepository;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class PersistenceActivitiesImpl
        implements PersistenceActivities {

    private final AttachmentPersistenceService
            persistenceService;

    private final AttachmentEncryptionRepository
            encryptionRepository;

    private final AttachmentRepository
            attachmentRepository;

    @Override
    public void create(
            UploadRequest request
    ) {

        AttachmentEntity entity =
                AttachmentEntity.builder()
                        .attachmentId(
                                request.metadata()
                                        .attachmentId()
                        )
                        .originalFilename(
                                request.metadata()
                                        .originalFilename()
                        )
                        .mimeType(
                                request.metadata()
                                        .mimeType()
                        )
                        .fileSize(
                                request.metadata()
                                        .fileSize()
                        )
                        .status(
                                AttachmentStatus.UPLOADED
                        )
                        .createdAt(
                                LocalDateTime.now()
                        )
                        .build();

        persistenceService
                .createAttachment(entity)
                .block();
    }

    @Override
    public void updateStatus(
            String attachmentId,
            AttachmentStatus status
    ) {

        persistenceService
                .updateStatus(
                        attachmentId,
                        status
                )
                .block();
    }

    @Override
    public void updateStorage(
            String attachmentId,
            StoredFiles files
    ) {

        attachmentRepository
                .findByAttachmentId(
                        attachmentId
                )
                .flatMap(entity -> {

                    entity.setThumbnailObjectKey(
                            files.thumbnailObjectKey()
                    );

                    entity.setOptimizedObjectKey(
                            files.optimizedObjectKey()
                    );

                    return attachmentRepository
                            .save(entity);
                })
                .block();
    }

    @Override
    public void saveEncryption(
            String attachmentId,
            EncryptionMetadata metadata
    ) {

        AttachmentEncryptionEntity entity =
                AttachmentEncryptionEntity.builder()
                        .attachmentId(
                                attachmentId
                        )
                        .encryptedDek(
                                metadata.encryptedDek()
                        )
                        .iv(
                                metadata.iv()
                        )
                        .algorithm(
                                metadata.algorithm()
                        )
                        .build();

        encryptionRepository
                .save(entity)
                .block();
    }
}