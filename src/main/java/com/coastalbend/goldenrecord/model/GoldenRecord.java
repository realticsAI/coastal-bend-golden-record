package com.coastalbend.goldenrecord.model;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "golden_records",
       uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "member_id"}),
       indexes = {
           @Index(name = "idx_care_manager", columnList = "tenant_id, care_manager"),
           @Index(name = "idx_enrollment", columnList = "tenant_id, enrollment_status")
       })
public class GoldenRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 64)
    private String tenantId;

    @Column(name = "member_id", nullable = false, length = 32)
    private String memberId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(length = 1)
    private String sex;

    @Column(name = "birth_year")
    private Integer birthYear;

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage;

    @Column(length = 20)
    private String phone;

    @Column(name = "care_manager", length = 64)
    private String careManager;

    @Column(name = "risk_tier")
    private Integer riskTier;

    @Column(name = "open_gaps", length = 100)
    private String openGaps;

    @Column(name = "last_contact_at")
    private Instant lastContactAt;

    @Column(name = "last_contact_outcome", length = 32)
    private String lastContactOutcome;

    @Column(name = "outreach_opt_out")
    private Boolean outreachOptOut;

    @Column(name = "enrollment_status", length = 20)
    private String enrollmentStatus;

    @Column(name = "snapshot_date", length = 10)
    private String snapshotDate;

    @Column(name = "source_updated_at")
    private Instant sourceUpdatedAt;

    @Column(name = "ingested_at")
    private Instant ingestedAt;

    @Column(name = "flagged")
    private Boolean flagged;

    @Column(name = "flag_reason", length = 255)
    private String flagReason;

    public GoldenRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public Integer getBirthYear() { return birthYear; }
    public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCareManager() { return careManager; }
    public void setCareManager(String careManager) { this.careManager = careManager; }

    public Integer getRiskTier() { return riskTier; }
    public void setRiskTier(Integer riskTier) { this.riskTier = riskTier; }

    public String getOpenGaps() { return openGaps; }
    public void setOpenGaps(String openGaps) { this.openGaps = openGaps; }

    public Instant getLastContactAt() { return lastContactAt; }
    public void setLastContactAt(Instant lastContactAt) { this.lastContactAt = lastContactAt; }

    public String getLastContactOutcome() { return lastContactOutcome; }
    public void setLastContactOutcome(String lastContactOutcome) { this.lastContactOutcome = lastContactOutcome; }

    public Boolean getOutreachOptOut() { return outreachOptOut; }
    public void setOutreachOptOut(Boolean outreachOptOut) { this.outreachOptOut = outreachOptOut; }

    public String getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(String enrollmentStatus) { this.enrollmentStatus = enrollmentStatus; }

    public String getSnapshotDate() { return snapshotDate; }
    public void setSnapshotDate(String snapshotDate) { this.snapshotDate = snapshotDate; }

    public Instant getSourceUpdatedAt() { return sourceUpdatedAt; }
    public void setSourceUpdatedAt(Instant sourceUpdatedAt) { this.sourceUpdatedAt = sourceUpdatedAt; }

    public Instant getIngestedAt() { return ingestedAt; }
    public void setIngestedAt(Instant ingestedAt) { this.ingestedAt = ingestedAt; }

    public Boolean getFlagged() { return flagged; }
    public void setFlagged(Boolean flagged) { this.flagged = flagged; }

    public String getFlagReason() { return flagReason; }
    public void setFlagReason(String flagReason) { this.flagReason = flagReason; }
}
