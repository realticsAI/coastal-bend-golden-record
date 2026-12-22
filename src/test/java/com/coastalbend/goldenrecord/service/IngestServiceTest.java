package com.coastalbend.goldenrecord.service;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import com.coastalbend.goldenrecord.repository.GoldenRecordRepository;
import com.coastalbend.goldenrecord.repository.IngestLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class IngestServiceTest {

    @Autowired
    private IngestService ingestService;

    @Autowired
    private GoldenRecordRepository recordRepo;

    @Autowired
    private IngestLogRepository ingestLogRepo;

    private String loadPage(int page) throws Exception {
        return new String(Files.readAllBytes(Paths.get("data/members_page_" + page + ".json")));
    }

    @Test
    void testIngestCreatesRecords() throws Exception {
        String json = loadPage(1);
        Map<String, Object> result = ingestService.ingestPage("coastal-bend", json);

        assertEquals("ingested", result.get("status"));
        assertEquals(25, result.get("records"));
        assertTrue((int) result.get("created") > 0);
    }

    @Test
    void testIdempotentReIngest() throws Exception {
        String json = loadPage(1);

        Map<String, Object> first = ingestService.ingestPage("coastal-bend", json);
        assertEquals("ingested", first.get("status"));

        Map<String, Object> second = ingestService.ingestPage("coastal-bend", json);
        assertEquals("skipped_duplicate", second.get("status"));
    }

    @Test
    void testOptOutNormalization() {
        assertTrue(IngestService.parseOptOut("TRUE"));
        assertTrue(IngestService.parseOptOut("1"));
        assertTrue(IngestService.parseOptOut("Y"));
        assertTrue(IngestService.parseOptOut("yes"));
        assertFalse(IngestService.parseOptOut(""));
        assertFalse(IngestService.parseOptOut("0"));
        assertFalse(IngestService.parseOptOut("N"));
        assertFalse(IngestService.parseOptOut("no"));
        assertFalse(IngestService.parseOptOut(null));
    }

    @Test
    void testTenantIsolation() throws Exception {
        String json = loadPage(1);
        ingestService.ingestPage("tenant-a", json);
        ingestService.ingestPage("tenant-b", json);

        long countA = recordRepo.countByTenantId("tenant-a");
        long countB = recordRepo.countByTenantId("tenant-b");
        assertEquals(countA, countB);
        assertTrue(countA > 0);

        Optional<GoldenRecord> fromA = recordRepo.findByTenantIdAndMemberId("tenant-a", "SYN-M-451768");
        Optional<GoldenRecord> fromB = recordRepo.findByTenantIdAndMemberId("tenant-b", "SYN-M-451768");
        assertTrue(fromA.isPresent());
        assertTrue(fromB.isPresent());
        assertNotEquals(fromA.get().getId(), fromB.get().getId());
    }

    @Test
    void testFlaggedRecords() throws Exception {
        String json = loadPage(1);
        ingestService.ingestPage("coastal-bend", json);

        long flagged = recordRepo.countByTenantIdAndFlagged("coastal-bend", true);
        assertTrue(flagged > 0);
    }

    @Test
    void testWorklistExcludesOptedOut() throws Exception {
        for (int i = 1; i <= 5; i++) {
            ingestService.ingestPage("coastal-bend", loadPage(i));
        }

        List<GoldenRecord> worklist = recordRepo.findWorklist("coastal-bend", "GSD");
        for (GoldenRecord r : worklist) {
            assertFalse(r.getOutreachOptOut());
            assertEquals("active", r.getEnrollmentStatus());
            assertNotNull(r.getPhone());
            assertFalse(r.getPhone().isEmpty());
            assertTrue(r.getOpenGaps().contains("GSD"));
        }
    }

    @Test
    void testWorklistPriorityOrder() throws Exception {
        for (int i = 1; i <= 5; i++) {
            ingestService.ingestPage("coastal-bend", loadPage(i));
        }

        List<GoldenRecord> worklist = recordRepo.findWorklist("coastal-bend", "GSD");
        assertFalse(worklist.isEmpty());

        for (int i = 1; i < worklist.size(); i++) {
            GoldenRecord prev = worklist.get(i - 1);
            GoldenRecord curr = worklist.get(i);
            assertTrue(prev.getRiskTier() >= curr.getRiskTier(),
                    "Worklist should be sorted by risk tier descending");
        }
    }
}
