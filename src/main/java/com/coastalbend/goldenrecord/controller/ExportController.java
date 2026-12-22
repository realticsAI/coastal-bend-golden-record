package com.coastalbend.goldenrecord.controller;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/export")
public class ExportController {

    private static final Logger log = LoggerFactory.getLogger(ExportController.class);
    private static final String CAMPAIGN_CODE = "CARE-GAP-2026-Q4";

    private final GoldenRecordRepository repo;

    public ExportController(GoldenRecordRepository repo) {
        this.repo = repo;
    }

    @GetMapping(value = "/sms", produces = "text/csv")
    public ResponseEntity<String> exportSmsCsv(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "GSD") String measure) {

        List<GoldenRecord> eligible = repo.findWorklist(tenantId, measure);

        log.info("SMS export requested: tenant={}, measure={}, eligible_count={}", tenantId, measure, eligible.size());

        StringBuilder csv = new StringBuilder();
        csv.append("member_id,first_name,last_name,phone,preferred_language,campaign_code\n");
        for (GoldenRecord r : eligible) {
            csv.append(r.getMemberId()).append(",");
            csv.append(escape(r.getFirstName())).append(",");
            csv.append(escape(r.getLastName())).append(",");
            csv.append(r.getPhone()).append(",");
            csv.append(r.getPreferredLanguage()).append(",");
            csv.append(CAMPAIGN_CODE).append("\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sms_export.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    @GetMapping(value = "/sms.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> exportSmsJson(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "GSD") String measure) {

        List<GoldenRecord> eligible = repo.findWorklist(tenantId, measure);
        List<Map<String, String>> rows = new ArrayList<>();

        log.info("SMS export (JSON) requested: tenant={}, measure={}, eligible_count={}", tenantId, measure, eligible.size());

        for (GoldenRecord r : eligible) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("member_id", r.getMemberId());
            row.put("first_name", r.getFirstName());
            row.put("last_name", r.getLastName());
            row.put("phone", r.getPhone());
            row.put("preferred_language", r.getPreferredLanguage());
            row.put("campaign_code", CAMPAIGN_CODE);
            rows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("campaign_code", CAMPAIGN_CODE);
        result.put("count", rows.size());
        result.put("data", rows);
        return ResponseEntity.ok(result);
    }

    private static String escape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
