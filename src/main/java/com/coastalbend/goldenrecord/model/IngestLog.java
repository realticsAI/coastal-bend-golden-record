package com.coastalbend.goldenrecord.model;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ingest_log",
       uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "snapshot_date", "page_number"}))
public class IngestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "snapshot_date", nullable = false)
    private String snapshotDate;

    @Column(name = "page_number", nullable = false)
    private Integer pageNumber;

    @Column(name = "record_count")
    private Integer recordCount;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Column(name = "ingested_at")
    private Instant ingestedAt;

    @Column(name = "created_count")
    private Integer createdCount;

    @Column(name = "updated_count")
    private Integer updatedCount;

    @Column(name = "skipped_count")
    private Integer skippedCount;

    @Column(name = "flagged_count")
    private Integer flaggedCount;

    public IngestLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getSnapshotDate() { return snapshotDate; }
    public void setSnapshotDate(String snapshotDate) { this.snapshotDate = snapshotDate; }

    public Integer getPageNumber() { return pageNumber; }
    public void setPageNumber(Integer pageNumber) { this.pageNumber = pageNumber; }

    public Integer getRecordCount() { return recordCount; }
    public void setRecordCount(Integer recordCount) { this.recordCount = recordCount; }

    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }

    public Instant getIngestedAt() { return ingestedAt; }
    public void setIngestedAt(Instant ingestedAt) { this.ingestedAt = ingestedAt; }

    public Integer getCreatedCount() { return createdCount; }
    public void setCreatedCount(Integer createdCount) { this.createdCount = createdCount; }

    public Integer getUpdatedCount() { return updatedCount; }
    public void setUpdatedCount(Integer updatedCount) { this.updatedCount = updatedCount; }

    public Integer getSkippedCount() { return skippedCount; }
    public void setSkippedCount(Integer skippedCount) { this.skippedCount = skippedCount; }

    public Integer getFlaggedCount() { return flaggedCount; }
    public void setFlaggedCount(Integer flaggedCount) { this.flaggedCount = flaggedCount; }
}
