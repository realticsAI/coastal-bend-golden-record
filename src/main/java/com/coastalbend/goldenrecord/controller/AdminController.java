package com.coastalbend.goldenrecord.controller;

import com.coastalbend.goldenrecord.model.IngestLog;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import com.coastalbend.goldenrecord.repository.IngestLogRepository;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/{tenantId}")
public class AdminController {

    private final GoldenRecordRepository recordRepo;
    private final IngestLogRepository ingestLogRepo;

    public AdminController(GoldenRecordRepository recordRepo,
                           IngestLogRepository ingestLogRepo) {
        this.recordRepo = recordRepo;
        this.ingestLogRepo = ingestLogRepo;
    }

    @GetMapping("/status")
    public Map<String, Object> status(@PathVariable String tenantId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenant_id", tenantId);
        result.put("total_records", recordRepo.countByTenantId(tenantId));
        result.put("active", recordRepo.countByTenantIdAndEnrollmentStatus(tenantId, "active"));
        result.put("pending", recordRepo.countByTenantIdAndEnrollmentStatus(tenantId, "pending"));
        result.put("deceased", recordRepo.countByTenantIdAndEnrollmentStatus(tenantId, "deceased"));
        result.put("flagged", recordRepo.countByTenantIdAndFlagged(tenantId, true));

        List<IngestLog> logs = ingestLogRepo.findByTenantIdOrderByIngestedAtDesc(tenantId);
        result.put("ingest_history", logs);
        return result;
    }
}
