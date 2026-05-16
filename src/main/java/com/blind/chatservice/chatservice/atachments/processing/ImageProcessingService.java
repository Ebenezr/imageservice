package com.blind.chatservice.chatservice.atachments.processing;


import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Service
public class ImageProcessingService {

    @Value("${app.upload.processed-dir}")
    private String processedDir;

    public ProcessedImages process(
            Path originalFile
    ) {

        try {

            Path outputDir =
                    Path.of(processedDir);

            Files.createDirectories(outputDir);

            String baseName =
                    UUID.randomUUID().toString();

            Path thumbnailPath =
                    outputDir.resolve(
                            baseName + "-thumb.jpg"
                    );

            Path optimizedPath =
                    outputDir.resolve(
                            baseName + "-optimized.jpg"
                    );

            // thumbnail
            Thumbnails.of(originalFile.toFile())
                    .size(300, 300)
                    .outputQuality(0.8)
                    .toFile(thumbnailPath.toFile());

            // optimized image
            Thumbnails.of(originalFile.toFile())
                    .size(1200, 1200)
                    .outputQuality(0.9)
                    .toFile(optimizedPath.toFile());

            log.info(
                    "Generated thumbnail: {}",
                    thumbnailPath
            );

            log.info(
                    "Generated optimized image: {}",
                    optimizedPath
            );

            return new ProcessedImages(
                    thumbnailPath.toString(),
                    optimizedPath.toString()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Image processing failed",
                    e
            );
        }
    }
}