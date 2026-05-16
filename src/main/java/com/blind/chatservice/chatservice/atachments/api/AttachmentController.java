package com.blind.chatservice.chatservice.atachments.api;


import com.blind.chatservice.chatservice.atachments.application.model.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService
            attachmentService;

    @PostMapping
    public Mono<ResponseEntity<String>> upload(
            @RequestPart("file")
            FilePart file
    ) {

        return attachmentService
                .upload(file)
                .thenReturn(
                        ResponseEntity.accepted()
                                .body("Upload started")
                );
    }
}