package com.blind.chatservice.chatservice.atachments.download;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/attachments")
@RequiredArgsConstructor
public class AttachmentDownloadController {

    private final AttachmentDownloadService
            downloadService;


    @GetMapping(
            value = "/{attachmentId}/thumbnail",
            produces = "image/webp"
    )
    public Mono<ResponseEntity<InputStreamResource>>
    thumbnail(
            @PathVariable String attachmentId
    ) {

        return downloadService
                .thumbnail(attachmentId)
                .map(stream ->

                        ResponseEntity.ok()
                                .contentType(
                                        MediaType.parseMediaType(
                                                "image/webp"
                                        )
                                )
                                .header(
                                        "Cache-Control",
                                        "public, max-age=31536000"
                                )
                                .body(
                                        new InputStreamResource(
                                                stream
                                        )
                                )
                );
    }

    @GetMapping("/{attachmentId}/download")
    public Mono<ResponseEntity<InputStreamResource>>
    download(
            @PathVariable String attachmentId
    ) {

        return downloadService.download(
                attachmentId
        ).map(result -> {

            InputStreamResource resource =
                    new InputStreamResource(
                            result.stream()
                    );

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\""
                                    + result.attachment()
                                    .getOriginalFilename()
                                    + "\""
                    )
                    .contentType(
                            MediaType.parseMediaType(
                                    "image/webp"
                            )
                    )
                    .body(resource);
        });
    }
}