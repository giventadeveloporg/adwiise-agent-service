package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for {@link com.adwiiseagent.domain.ProfileAppointment}. status defaults to SCHEDULED and source to ADMIN_MANUAL when omitted on create.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileAppointmentDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    private Long publicProfileId;

    private Long profileServiceId;

    private Long audienceContactId;

    @Size(max = 32)
    private String source;

    @Size(max = 32)
    private String status;

    @Size(max = 1024)
    private String externalEventUri;

    @Size(max = 1024)
    private String externalInviteeUri;

    @Size(max = 1024)
    private String eventTypeUri;

    @Size(max = 255)
    private String eventTypeName;

    @Size(max = 255)
    private String inviteeName;

    @NotNull
    @Size(max = 255)
    private String inviteeEmail;

    @Size(max = 64)
    private String inviteePhone;

    @NotNull
    private ZonedDateTime startAt;

    @NotNull
    private ZonedDateTime endAt;

    @Size(max = 64)
    private String inviteeTimeZone;

    @Size(max = 32)
    private String locationType;

    @Size(max = 1024)
    private String locationValue;

    private String answersJson;

    @Size(max = 1000)
    private String cancelReason;

    private ZonedDateTime cancelledAt;

    @Size(max = 1024)
    private String rescheduleUrl;

    @Size(max = 1024)
    private String cancelUrl;

    @Size(max = 2000)
    private String ownerNotes;

    private ZonedDateTime createdAt;

    private ZonedDateTime updatedAt;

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
        if (!(o instanceof ProfileAppointmentDTO)) {
            return false;
        }
        ProfileAppointmentDTO other = (ProfileAppointmentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "ProfileAppointmentDTO{id=" + getId() + ", tenantId='" + getTenantId() + "'}";
    }
}
