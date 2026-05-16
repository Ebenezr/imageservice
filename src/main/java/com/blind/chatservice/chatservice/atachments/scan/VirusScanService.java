package com.blind.chatservice.chatservice.atachments.scan;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import xyz.capybara.clamav.ClamavClient;
import xyz.capybara.clamav.commands.scan.result.ScanResult;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class VirusScanService {

    @Value("${clamav.host}")
    private String host;

    @Value("${clamav.port}")
    private int port;

    public void scan(Path filePath) {

        try (
                FileInputStream inputStream =
                        new FileInputStream(
                                filePath.toFile()
                        )
        ) {

            ClamavClient client =
                    new ClamavClient(host, port);

            ScanResult result =
                    client.scan(inputStream);

            if (!"OK".equalsIgnoreCase(
                    result.getStatus().name()
            )) {

                throw new RuntimeException(
                        "Virus detected: "
                                + result.getStatus()
                );
            }

            log.info(
                    "Virus scan passed: {}",
                    filePath
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Virus scan failed",
                    e
            );
        }
    }
}