package com.blind.chatservice.chatservice.atachments.persistence.encryption;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AttachmentEncryptionRepository
        extends ReactiveCrudRepository<
        AttachmentEncryptionEntity,
        Long> {

    Mono<AttachmentEncryptionEntity>
    findByAttachmentId(
            String attachmentId
    );
}