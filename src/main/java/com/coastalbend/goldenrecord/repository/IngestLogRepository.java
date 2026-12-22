package com.coastalbend.goldenrecord.repository;

import com.coastalbend.goldenrecord.model.IngestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IngestLogRepository extends JpaRepository<IngestLog, Long> {

    Optional<IngestLog> findByTenantIdAndSnapshotDateAndPageNumber(
            String tenantId, String snapshotDate, Integer pageNumber);

    List<IngestLog> findByTenantIdOrderByIngestedAtDesc(String tenantId);
}
