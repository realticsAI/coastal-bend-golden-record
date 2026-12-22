package com.coastalbend.goldenrecord.controller;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/members")
public class MemberController {

    private final GoldenRecordRepository repo;

    public MemberController(GoldenRecordRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<GoldenRecord> getById(
            @PathVariable String tenantId,
            @PathVariable String memberId) {
        return repo.findByTenantIdAndMemberId(tenantId, memberId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<GoldenRecord>> search(
            @PathVariable String tenantId,
            @RequestParam String q) {
        return ResponseEntity.ok(repo.search(tenantId, q));
    }

    @GetMapping("/worklist")
    public ResponseEntity<List<GoldenRecord>> worklist(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "GSD") String measure,
            @RequestParam(required = false) String careManager) {
        List<GoldenRecord> results;
        if (careManager != null && !careManager.isEmpty()) {
            results = repo.findWorklistByCareManager(tenantId, measure, careManager);
        } else {
            results = repo.findWorklist(tenantId, measure);
        }
        return ResponseEntity.ok(results);
    }
}
