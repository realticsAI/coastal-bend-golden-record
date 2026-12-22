package com.coastalbend.goldenrecord.controller;

import com.coastalbend.goldenrecord.service.IngestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/ingest")
public class IngestController {

    private final IngestService ingestService;

    public IngestController(IngestService ingestService) {
        this.ingestService = ingestService;
    }

    @PostMapping("/{tenantId}")
    public ResponseEntity<Map<String, Object>> ingestPage(
            @PathVariable String tenantId,
            @RequestBody String body) {
        Map<String, Object> result = ingestService.ingestPage(tenantId, body);
        return ResponseEntity.ok(result);
    }
}
