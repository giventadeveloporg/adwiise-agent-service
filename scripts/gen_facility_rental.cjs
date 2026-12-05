const fs = require('fs');
const path = require('path');

const sqlPath =
  'F:/project_workspace/adwiise-agent-database-repo/SQLS/migrations/20261205180000_facility_rental_booking.sql';
const liquibaseDir =
  'F:/project_workspace/adwiise-agent-service/src/main/resources/config/liquibase/changelog';
const base =
  'F:/project_workspace/adwiise-agent-service/src/main/java/com/adwiiseagent';

const sql = fs.readFileSync(sqlPath, 'utf8');
const xml = `<?xml version="1.0" encoding="utf-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <!--
        Facility rental booking tables. Same SQL as
        adwiise-agent-database-repo SQLS/migrations/20261205180000_facility_rental_booking.sql
    -->
    <changeSet id="20261205180000-1" author="system" dbms="postgresql">
        <preConditions onFail="MARK_RAN">
            <tableExists tableName="tenant_settings"/>
        </preConditions>
        <sql splitStatements="false"><![CDATA[
${sql}
        ]]></sql>
    </changeSet>
</databaseChangeLog>
`;
fs.writeFileSync(path.join(liquibaseDir, '20261205180000_facility_rental_booking.xml'), xml);
console.log('Wrote liquibase');

function write(rel, content) {
  const full = path.join(base, rel);
  fs.mkdirSync(path.dirname(full), { recursive: true });
  fs.writeFileSync(full, content);
  console.log('Wrote', rel);
}

// --- FacilitySpace ---
write(
  'domain/FacilitySpace.java',
  `package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_space")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilitySpace implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilitySpaceSeq")
    @SequenceGenerator(name = "facilitySpaceSeq", sequenceName = "public.facility_space_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @NotNull
    @Size(max = 128)
    @Column(name = "slug", length = 128, nullable = false)
    private String slug;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "capacity")
    private Integer capacity;

    @Size(max = 1024)
    @Column(name = "address_text", length = 1024)
    private String addressText;

    @Column(name = "image_urls_json", columnDefinition = "text")
    private String imageUrlsJson;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "is_public")
    private Boolean isPublic = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "school_facility_id")
    private Long schoolFacilityId;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getAddressText() { return addressText; }
    public void setAddressText(String addressText) { this.addressText = addressText; }
    public String getImageUrlsJson() { return imageUrlsJson; }
    public void setImageUrlsJson(String imageUrlsJson) { this.imageUrlsJson = imageUrlsJson; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Long getSchoolFacilityId() { return schoolFacilityId; }
    public void setSchoolFacilityId(Long schoolFacilityId) { this.schoolFacilityId = schoolFacilityId; }
    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }
    public ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilitySpace)) return false;
        return id != null && id.equals(((FacilitySpace) o).id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() { return "FacilitySpace{id=" + id + "}"; }
}
`
);

write(
  'domain/FacilityRatePlan.java',
  `package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_rate_plan")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityRatePlan implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilityRatePlanSeq")
    @SequenceGenerator(name = "facilityRatePlanSeq", sequenceName = "public.facility_rate_plan_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "facility_space_id", nullable = false)
    private Long facilitySpaceId;

    @NotNull
    @Size(max = 32)
    @Column(name = "rate_type", length = 32, nullable = false)
    private String rateType;

    @NotNull
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @NotNull
    @Size(max = 3)
    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "USD";

    @Column(name = "min_hours", precision = 10, scale = 2)
    private BigDecimal minHours;

    @NotNull
    @Column(name = "deposit_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Size(max = 255)
    @Column(name = "label", length = 255)
    private String label;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public Long getFacilitySpaceId() { return facilitySpaceId; }
    public void setFacilitySpaceId(Long facilitySpaceId) { this.facilitySpaceId = facilitySpaceId; }
    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getMinHours() { return minHours; }
    public void setMinHours(BigDecimal minHours) { this.minHours = minHours; }
    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }
    public ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityRatePlan)) return false;
        return id != null && id.equals(((FacilityRatePlan) o).id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() { return "FacilityRatePlan{id=" + id + "}"; }
}
`
);

write(
  'domain/FacilityBlackout.java',
  `package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_blackout")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityBlackout implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilityBlackoutSeq")
    @SequenceGenerator(name = "facilityBlackoutSeq", sequenceName = "public.facility_blackout_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @Column(name = "facility_space_id")
    private Long facilitySpaceId;

    @NotNull
    @Column(name = "start_at", nullable = false)
    private ZonedDateTime startAt;

    @NotNull
    @Column(name = "end_at", nullable = false)
    private ZonedDateTime endAt;

    @Size(max = 1024)
    @Column(name = "reason", length = 1024)
    private String reason;

    @Column(name = "all_day")
    private Boolean allDay = false;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public Long getFacilitySpaceId() { return facilitySpaceId; }
    public void setFacilitySpaceId(Long facilitySpaceId) { this.facilitySpaceId = facilitySpaceId; }
    public ZonedDateTime getStartAt() { return startAt; }
    public void setStartAt(ZonedDateTime startAt) { this.startAt = startAt; }
    public ZonedDateTime getEndAt() { return endAt; }
    public void setEndAt(ZonedDateTime endAt) { this.endAt = endAt; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Boolean getAllDay() { return allDay; }
    public void setAllDay(Boolean allDay) { this.allDay = allDay; }
    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }
    public ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityBlackout)) return false;
        return id != null && id.equals(((FacilityBlackout) o).id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() { return "FacilityBlackout{id=" + id + "}"; }
}
`
);

write(
  'domain/FacilityBooking.java',
  `package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_booking")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityBooking implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilityBookingSeq")
    @SequenceGenerator(name = "facilityBookingSeq", sequenceName = "public.facility_booking_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "facility_space_id", nullable = false)
    private Long facilitySpaceId;

    @Column(name = "rate_plan_id")
    private Long ratePlanId;

    @NotNull
    @Size(max = 255)
    @Column(name = "requester_name", length = 255, nullable = false)
    private String requesterName;

    @NotNull
    @Size(max = 255)
    @Column(name = "requester_email", length = 255, nullable = false)
    private String requesterEmail;

    @Size(max = 64)
    @Column(name = "requester_phone", length = 64)
    private String requesterPhone;

    @Size(max = 255)
    @Column(name = "organization_name", length = 255)
    private String organizationName;

    @Size(max = 1024)
    @Column(name = "purpose", length = 1024)
    private String purpose;

    @NotNull
    @Column(name = "start_at", nullable = false)
    private ZonedDateTime startAt;

    @NotNull
    @Column(name = "end_at", nullable = false)
    private ZonedDateTime endAt;

    @NotNull
    @Size(max = 32)
    @Column(name = "status", length = 32, nullable = false)
    private String status = "REQUESTED";

    @NotNull
    @Column(name = "quoted_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal quotedAmount = BigDecimal.ZERO;

    @NotNull
    @Column(name = "deposit_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @NotNull
    @Size(max = 3)
    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "USD";

    @Size(max = 255)
    @Column(name = "stripe_payment_intent_id", length = 255)
    private String stripePaymentIntentId;

    @Size(max = 255)
    @Column(name = "stripe_charge_id", length = 255)
    private String stripeChargeId;

    @Column(name = "admin_notes", columnDefinition = "text")
    private String adminNotes;

    @Column(name = "user_profile_id")
    private Long userProfileId;

    @Column(name = "answers_json", columnDefinition = "text")
    private String answersJson;

    @Column(name = "deposit_due_at")
    private ZonedDateTime depositDueAt;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public Long getFacilitySpaceId() { return facilitySpaceId; }
    public void setFacilitySpaceId(Long facilitySpaceId) { this.facilitySpaceId = facilitySpaceId; }
    public Long getRatePlanId() { return ratePlanId; }
    public void setRatePlanId(Long ratePlanId) { this.ratePlanId = ratePlanId; }
    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public String getRequesterEmail() { return requesterEmail; }
    public void setRequesterEmail(String requesterEmail) { this.requesterEmail = requesterEmail; }
    public String getRequesterPhone() { return requesterPhone; }
    public void setRequesterPhone(String requesterPhone) { this.requesterPhone = requesterPhone; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public ZonedDateTime getStartAt() { return startAt; }
    public void setStartAt(ZonedDateTime startAt) { this.startAt = startAt; }
    public ZonedDateTime getEndAt() { return endAt; }
    public void setEndAt(ZonedDateTime endAt) { this.endAt = endAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getQuotedAmount() { return quotedAmount; }
    public void setQuotedAmount(BigDecimal quotedAmount) { this.quotedAmount = quotedAmount; }
    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStripePaymentIntentId() { return stripePaymentIntentId; }
    public void setStripePaymentIntentId(String stripePaymentIntentId) { this.stripePaymentIntentId = stripePaymentIntentId; }
    public String getStripeChargeId() { return stripeChargeId; }
    public void setStripeChargeId(String stripeChargeId) { this.stripeChargeId = stripeChargeId; }
    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    public Long getUserProfileId() { return userProfileId; }
    public void setUserProfileId(Long userProfileId) { this.userProfileId = userProfileId; }
    public String getAnswersJson() { return answersJson; }
    public void setAnswersJson(String answersJson) { this.answersJson = answersJson; }
    public ZonedDateTime getDepositDueAt() { return depositDueAt; }
    public void setDepositDueAt(ZonedDateTime depositDueAt) { this.depositDueAt = depositDueAt; }
    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }
    public ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityBooking)) return false;
        return id != null && id.equals(((FacilityBooking) o).id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() { return "FacilityBooking{id=" + id + "}"; }
}
`
);

console.log('Domain entities done');
