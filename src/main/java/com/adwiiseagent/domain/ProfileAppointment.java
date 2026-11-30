package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * An appointment booked with the owner of a personal profile site (from the owner's Calendly or typed in the admin).
 */
@Entity
@Table(name = "profile_appointment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileAppointment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "profileAppointmentSeq")
    @SequenceGenerator(name = "profileAppointmentSeq", sequenceName = "public.profile_appointment_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "public_profile_id", nullable = false)
    private Long publicProfileId;

    @Column(name = "profile_service_id")
    private Long profileServiceId;

    @Column(name = "audience_contact_id")
    private Long audienceContactId;

    @NotNull
    @Size(max = 32)
    @Column(name = "source", length = 32, nullable = false)
    private String source;

    @NotNull
    @Size(max = 32)
    @Column(name = "status", length = 32, nullable = false)
    private String status = "SCHEDULED";

    @Size(max = 1024)
    @Column(name = "external_event_uri", length = 1024)
    private String externalEventUri;

    @Size(max = 1024)
    @Column(name = "external_invitee_uri", length = 1024)
    private String externalInviteeUri;

    @Size(max = 1024)
    @Column(name = "event_type_uri", length = 1024)
    private String eventTypeUri;

    @Size(max = 255)
    @Column(name = "event_type_name", length = 255)
    private String eventTypeName;

    @Size(max = 255)
    @Column(name = "invitee_name", length = 255)
    private String inviteeName;

    @NotNull
    @Size(max = 255)
    @Column(name = "invitee_email", length = 255, nullable = false)
    private String inviteeEmail;

    @Size(max = 64)
    @Column(name = "invitee_phone", length = 64)
    private String inviteePhone;

    @NotNull
    @Column(name = "start_at", nullable = false)
    private ZonedDateTime startAt;

    @NotNull
    @Column(name = "end_at", nullable = false)
    private ZonedDateTime endAt;

    @Size(max = 64)
    @Column(name = "invitee_time_zone", length = 64)
    private String inviteeTimeZone;

    @Size(max = 32)
    @Column(name = "location_type", length = 32)
    private String locationType;

    @Size(max = 1024)
    @Column(name = "location_value", length = 1024)
    private String locationValue;

    @Column(name = "answers_json", columnDefinition = "text")
    private String answersJson;

    @Size(max = 1000)
    @Column(name = "cancel_reason", length = 1000)
    private String cancelReason;

    @Column(name = "cancelled_at")
    private ZonedDateTime cancelledAt;

    @Size(max = 1024)
    @Column(name = "reschedule_url", length = 1024)
    private String rescheduleUrl;

    @Size(max = 1024)
    @Column(name = "cancel_url", length = 1024)
    private String cancelUrl;

    @Size(max = 2000)
    @Column(name = "owner_notes", length = 2000)
    private String ownerNotes;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @PrePersist
    void onCreate() {
        ZonedDateTime now = ZonedDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (status == null) {
            status = "SCHEDULED";
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = ZonedDateTime.now();
        if (status == null) {
            status = "SCHEDULED";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getPublicProfileId() {
        return publicProfileId;
    }

    public void setPublicProfileId(Long publicProfileId) {
        this.publicProfileId = publicProfileId;
    }

    public Long getProfileServiceId() {
        return profileServiceId;
    }

    public void setProfileServiceId(Long profileServiceId) {
        this.profileServiceId = profileServiceId;
    }

    public Long getAudienceContactId() {
        return audienceContactId;
    }

    public void setAudienceContactId(Long audienceContactId) {
        this.audienceContactId = audienceContactId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExternalEventUri() {
        return externalEventUri;
    }

    public void setExternalEventUri(String externalEventUri) {
        this.externalEventUri = externalEventUri;
    }

    public String getExternalInviteeUri() {
        return externalInviteeUri;
    }

    public void setExternalInviteeUri(String externalInviteeUri) {
        this.externalInviteeUri = externalInviteeUri;
    }

    public String getEventTypeUri() {
        return eventTypeUri;
    }

    public void setEventTypeUri(String eventTypeUri) {
        this.eventTypeUri = eventTypeUri;
    }

    public String getEventTypeName() {
        return eventTypeName;
    }

    public void setEventTypeName(String eventTypeName) {
        this.eventTypeName = eventTypeName;
    }

    public String getInviteeName() {
        return inviteeName;
    }

    public void setInviteeName(String inviteeName) {
        this.inviteeName = inviteeName;
    }

    public String getInviteeEmail() {
        return inviteeEmail;
    }

    public void setInviteeEmail(String inviteeEmail) {
        this.inviteeEmail = inviteeEmail;
    }

    public String getInviteePhone() {
        return inviteePhone;
    }

    public void setInviteePhone(String inviteePhone) {
        this.inviteePhone = inviteePhone;
    }

    public ZonedDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(ZonedDateTime startAt) {
        this.startAt = startAt;
    }

    public ZonedDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(ZonedDateTime endAt) {
        this.endAt = endAt;
    }

    public String getInviteeTimeZone() {
        return inviteeTimeZone;
    }

    public void setInviteeTimeZone(String inviteeTimeZone) {
        this.inviteeTimeZone = inviteeTimeZone;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public String getLocationValue() {
        return locationValue;
    }

    public void setLocationValue(String locationValue) {
        this.locationValue = locationValue;
    }

    public String getAnswersJson() {
        return answersJson;
    }

    public void setAnswersJson(String answersJson) {
        this.answersJson = answersJson;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public ZonedDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(ZonedDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getRescheduleUrl() {
        return rescheduleUrl;
    }

    public void setRescheduleUrl(String rescheduleUrl) {
        this.rescheduleUrl = rescheduleUrl;
    }

    public String getCancelUrl() {
        return cancelUrl;
    }

    public void setCancelUrl(String cancelUrl) {
        this.cancelUrl = cancelUrl;
    }

    public String getOwnerNotes() {
        return ownerNotes;
    }

    public void setOwnerNotes(String ownerNotes) {
        this.ownerNotes = ownerNotes;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProfileAppointment)) {
            return false;
        }
        return getId() != null && getId().equals(((ProfileAppointment) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ProfileAppointment{id=" + getId() + ", tenantId='" + getTenantId() + "'}";
    }
}
