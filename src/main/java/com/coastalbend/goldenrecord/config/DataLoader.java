package com.coastalbend.goldenrecord.config;

import com.coastalbend.goldenrecord.service.IngestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private static final String DEFAULT_TENANT = "coastal-bend";

    private final IngestService ingestService;

    public DataLoader(IngestService ingestService) {
        this.ingestService = ingestService;
    }

    @Override
    public void run(String... args) {
        Path dataDir = Paths.get("data");
        if (!Files.isDirectory(dataDir)) {
            log.info("No data/ directory found, skipping auto-ingest");
            return;
        }

        try (Stream<Path> files = Files.list(dataDir)) {
            files.filter(p -> p.getFileName().toString().startsWith("members_page_"))
                 .filter(p -> p.toString().endsWith(".json"))
                 .sorted()
                 .forEach(p -> {
                     try {
                         String content = new String(Files.readAllBytes(p));
                         ingestService.ingestPage(DEFAULT_TENANT, content);
                     } catch (IOException e) {
                         log.error("Failed to load file: {}", p.getFileName(), e);
                     }
                 });
        } catch (IOException e) {
            log.error("Failed to list data directory", e);
        }
    }
}
