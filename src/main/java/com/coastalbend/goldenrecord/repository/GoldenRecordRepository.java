package com.coastalbend.goldenrecord.repository;

import com.coastalbend.goldenrecord.model.GoldenRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GoldenRecordRepository extends JpaRepository<GoldenRecord, Long> {

    Optional<GoldenRecord> findByTenantIdAndMemberId(String tenantId, String memberId);

    List<GoldenRecord> findByTenantIdAndCareManager(String tenantId, String careManager);

    @Query("SELECT g FROM GoldenRecord g WHERE g.tenantId = :tenantId " +
           "AND g.enrollmentStatus = 'active' " +
           "AND g.outreachOptOut = false " +
           "AND g.phone IS NOT NULL AND g.phone <> '' " +
           "AND g.openGaps LIKE %:measure% " +
           "ORDER BY g.riskTier DESC, g.lastContactAt ASC NULLS FIRST")
    List<GoldenRecord> findWorklist(@Param("tenantId") String tenantId,
                                    @Param("measure") String measure);

    @Query("SELECT g FROM GoldenRecord g WHERE g.tenantId = :tenantId " +
           "AND g.enrollmentStatus = 'active' " +
           "AND g.outreachOptOut = false " +
           "AND g.phone IS NOT NULL AND g.phone <> '' " +
           "AND g.openGaps LIKE %:measure% " +
           "AND g.careManager = :careManager " +
           "ORDER BY g.riskTier DESC, g.lastContactAt ASC NULLS FIRST")
    List<GoldenRecord> findWorklistByCareManager(@Param("tenantId") String tenantId,
                                                  @Param("measure") String measure,
                                                  @Param("careManager") String careManager);

    @Query("SELECT g FROM GoldenRecord g WHERE g.tenantId = :tenantId " +
           "AND (LOWER(g.firstName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(g.lastName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR g.memberId LIKE CONCAT('%', :q, '%'))")
    List<GoldenRecord> search(@Param("tenantId") String tenantId, @Param("q") String q);

    long countByTenantId(String tenantId);

    long countByTenantIdAndFlagged(String tenantId, Boolean flagged);

    long countByTenantIdAndEnrollmentStatus(String tenantId, String status);
}
