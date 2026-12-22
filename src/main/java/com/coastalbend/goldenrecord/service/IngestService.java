package com.coastalbend.goldenrecord.service;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import com.coastalbend.goldenrecord.model.IngestLog;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import com.coastalbend.goldenrecord.repository.IngestLogRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
public class IngestService {

    private static final Logger log = LoggerFactory.getLogger(IngestService.class);
    private static final Set<String> OPT_OUT_TRUE = new HashSet<>(
            Arrays.asList("true", "1", "y", "yes"));

    private final GoldenRecordRepository recordRepo;
    private final IngestLogRepository ingestLogRepo;
    private final ObjectMapper mapper;

    public IngestService(GoldenRecordRepository recordRepo,
                         IngestLogRepository ingestLogRepo,
                         ObjectMapper mapper) {
        this.recordRepo = recordRepo;
        this.ingestLogRepo = ingestLogRepo;
        this.mapper = mapper;
    }

    @Transactional
    public Map<String, Object> ingestPage(String tenantId, String jsonContent) {
        try {
            JsonNode root = mapper.readTree(jsonContent);
            String snapshotDate = root.path("snapshot_date").asText();
            int page = root.path("page").asInt();
            JsonNode data = root.path("data");

            String contentHash = sha256(jsonContent);

            Optional<IngestLog> existing = ingestLogRepo
                    .findByTenantIdAndSnapshotDateAndPageNumber(tenantId, snapshotDate, page);
            if (existing.isPresent() && contentHash.equals(existing.get().getContentHash())) {
                log.info("Skipping duplicate ingest: tenant={}, snapshot={}, page={}",
                        tenantId, snapshotDate, page);
                Map<String, Object> result = new HashMap<>();
                result.put("status", "skipped_duplicate");
                result.put("snapshot_date", snapshotDate);
                result.put("page", page);
                return result;
            }

            int created = 0, updated = 0, skipped = 0, flagged = 0;

            for (JsonNode node : data) {
                MergeResult mr = mergeRecord(tenantId, snapshotDate, node);
                switch (mr) {
                    case CREATED: created++; break;
                    case UPDATED: updated++; break;
                    case SKIPPED: skipped++; break;
                    case FLAGGED: flagged++; break;
                }
            }

            IngestLog il = existing.orElse(new IngestLog());
            il.setTenantId(tenantId);
            il.setSnapshotDate(snapshotDate);
            il.setPageNumber(page);
            il.setRecordCount(data.size());
            il.setContentHash(contentHash);
            il.setIngestedAt(Instant.now());
            il.setCreatedCount(created);
            il.setUpdatedCount(updated);
            il.setSkippedCount(skipped);
            il.setFlaggedCount(flagged);
            ingestLogRepo.save(il);

            log.info("Ingested: tenant={}, snapshot={}, page={}, created={}, updated={}, skipped={}, flagged={}",
                    tenantId, snapshotDate, page, created, updated, skipped, flagged);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("status", "ingested");
            result.put("snapshot_date", snapshotDate);
            result.put("page", page);
            result.put("records", data.size());
            result.put("created", created);
            result.put("updated", updated);
            result.put("skipped", skipped);
            result.put("flagged", flagged);
            return result;

        } catch (Exception e) {
            log.error("Ingest failed for tenant={}", tenantId, e);
            throw new RuntimeException("Ingest failed: " + e.getMessage(), e);
        }
    }

    private MergeResult mergeRecord(String tenantId, String snapshotDate, JsonNode node) {
        String memberId = node.path("member_id").asText();
        Optional<GoldenRecord> existingOpt = recordRepo.findByTenantIdAndMemberId(tenantId, memberId);

        GoldenRecord record = existingOpt.orElse(new GoldenRecord());
        boolean isNew = !existingOpt.isPresent();

        Instant sourceTime = parseContactTime(node.path("last_contact_at"));
        if (!isNew && record.getSourceUpdatedAt() != null && sourceTime != null
                && sourceTime.isBefore(record.getSourceUpdatedAt())) {
            return MergeResult.SKIPPED;
        }

        record.setTenantId(tenantId);
        record.setMemberId(memberId);
        record.setFirstName(node.path("first_name").asText(null));
        record.setLastName(node.path("last_name").asText(null));
        record.setSex(node.path("sex").asText(null));
        record.setBirthYear(node.path("birth_year").isInt() ? node.path("birth_year").asInt() : null);
        record.setPreferredLanguage(node.path("preferred_language").asText(null));
        record.setPhone(node.path("phone").asText(""));
        record.setCareManager(node.path("care_manager").asText(null));
        record.setRiskTier(node.path("risk_tier").isInt() ? node.path("risk_tier").asInt() : null);
        record.setOpenGaps(joinGaps(node.path("open_gaps")));
        record.setLastContactAt(sourceTime);
        record.setLastContactOutcome(node.path("last_contact_outcome").asText(null));
        record.setOutreachOptOut(parseOptOut(node.path("outreach_opt_out").asText("")));
        record.setEnrollmentStatus(node.path("enrollment_status").asText("active"));
        record.setSnapshotDate(snapshotDate);
        record.setSourceUpdatedAt(sourceTime != null ? sourceTime : Instant.now());
        record.setIngestedAt(Instant.now());

        List<String> flags = new ArrayList<>();
        if (record.getPhone() == null || record.getPhone().trim().isEmpty()) {
            flags.add("missing_phone");
        }
        if ("deceased".equals(record.getEnrollmentStatus())) {
            flags.add("deceased");
        }
        record.setFlagged(!flags.isEmpty());
        record.setFlagReason(flags.isEmpty() ? null : String.join(", ", flags));

        recordRepo.save(record);
        return flags.isEmpty()
                ? (isNew ? MergeResult.CREATED : MergeResult.UPDATED)
                : MergeResult.FLAGGED;
    }

    static boolean parseOptOut(String value) {
        if (value == null) return false;
        return OPT_OUT_TRUE.contains(value.trim().toLowerCase());
    }

    private Instant parseContactTime(JsonNode node) {
        if (node == null || node.isNull() || node.asText().isEmpty()) return null;
        try {
            return Instant.parse(node.asText());
        } catch (Exception e) {
            return null;
        }
    }

    private String joinGaps(JsonNode gapsNode) {
        if (gapsNode == null || !gapsNode.isArray()) return "";
        List<String> gaps = new ArrayList<>();
        for (JsonNode g : gapsNode) {
            gaps.add(g.asText());
        }
        Collections.sort(gaps);
        return String.join(",", gaps);
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private enum MergeResult {
        CREATED, UPDATED, SKIPPED, FLAGGED
    }
}
