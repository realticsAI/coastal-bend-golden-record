package com.coastalbend.goldenrecord.controller;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/export")
public class ExportController {

    private final GoldenRecordRepository repo;

    public ExportController(GoldenRecordRepository repo) {
        this.repo = repo;
    }

    @GetMapping(value = "/sms", produces = "text/csv")
    public ResponseEntity<String> exportSmsCsv(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "GSD") String measure) {

        List<GoldenRecord> eligible = repo.findWorklist(tenantId, measure);

        StringBuilder csv = new StringBuilder();
        csv.append("member_id,first_name,last_name,phone,preferred_language,open_gaps\n");
        for (GoldenRecord r : eligible) {
            csv.append(r.getMemberId()).append(",");
            csv.append(escape(r.getFirstName())).append(",");
            csv.append(escape(r.getLastName())).append(",");
            csv.append(r.getPhone()).append(",");
            csv.append(r.getPreferredLanguage()).append(",");
            csv.append(r.getOpenGaps()).append("\n");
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

        for (GoldenRecord r : eligible) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("member_id", r.getMemberId());
            row.put("first_name", r.getFirstName());
            row.put("last_name", r.getLastName());
            row.put("phone", r.getPhone());
            row.put("preferred_language", r.getPreferredLanguage());
            row.put("open_gaps", r.getOpenGaps());
            rows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("measure", measure);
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
