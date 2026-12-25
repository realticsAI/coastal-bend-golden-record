package com.coastalbend.goldenrecord.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> index() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("service", "Coastal Bend Golden Record Service");
        info.put("version", "1.0.0");
        info.put("status", "UP");
        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("health", "/health");
        endpoints.put("ready", "/ready");
        endpoints.put("admin_status", "/api/v1/admin/{tenantId}/status");
        endpoints.put("ingest", "POST /api/v1/ingest/{tenantId}");
        endpoints.put("member_lookup", "/api/v1/tenants/{tenantId}/members/{memberId}");
        endpoints.put("search", "/api/v1/tenants/{tenantId}/members/search?q={query}");
        endpoints.put("worklist", "/api/v1/tenants/{tenantId}/members/worklist?measure={measure}");
        endpoints.put("sms_export_csv", "/api/v1/tenants/{tenantId}/export/sms");
        endpoints.put("sms_export_json", "/api/v1/tenants/{tenantId}/export/sms.json");
        info.put("endpoints", endpoints);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("status", "UP");
        status.put("service", "golden-record-service");
        return ResponseEntity.ok(status);
    }

    @GetMapping("/ready")
    public ResponseEntity<Map<String, String>> ready() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("status", "READY");
        return ResponseEntity.ok(status);
    }
}
