package com.blind.chatservice.chatservice.atachments.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AttachmentRepository
        extends ReactiveCrudRepository<
        AttachmentEntity,
        Long> {

    Mono<AttachmentEntity>
    findByAttachmentId(String attachmentId);
}