package com.blind.chatservice.chatservice.atachments.application;


import com.blind.chatservice.chatservice.atachments.domain.AttachmentStatus;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentEntity;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
public class AttachmentPersistenceService {

    private final AttachmentRepository
            repository;

    public Mono<Void> createAttachment(
            AttachmentEntity entity
    ) {

        return repository.save(entity)
                .then();
    }

    public Mono<Void> updateStatus(
            String attachmentId,
            AttachmentStatus status
    ) {

        return repository.findByAttachmentId(
                        attachmentId
                )
                .flatMap(entity -> {

                    entity.setStatus(status);

                    return repository.save(entity);
                })
                .then();
    }
}