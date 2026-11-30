package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Filters for GET /api/profile-appointments, e.g. {@code ?startAt.greaterThanOrEqual=2026-12-01T00:00:00Z&status.in=SCHEDULED&sort=startAt,asc}.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileAppointmentCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter publicProfileId;
    private LongFilter profileServiceId;
    private StringFilter source;
    private StringFilter status;
    private StringFilter inviteeEmail;
    private StringFilter inviteeName;
    private StringFilter eventTypeName;
    private ZonedDateTimeFilter startAt;
    private ZonedDateTimeFilter endAt;
    private ZonedDateTimeFilter createdAt;
    private ZonedDateTimeFilter updatedAt;

    private Boolean distinct;

    public ProfileAppointmentCriteria() {}

    public ProfileAppointmentCriteria(ProfileAppointmentCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.publicProfileId = other.publicProfileId == null ? null : other.publicProfileId.copy();
        this.profileServiceId = other.profileServiceId == null ? null : other.profileServiceId.copy();
        this.source = other.source == null ? null : other.source.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.inviteeEmail = other.inviteeEmail == null ? null : other.inviteeEmail.copy();
        this.inviteeName = other.inviteeName == null ? null : other.inviteeName.copy();
        this.eventTypeName = other.eventTypeName == null ? null : other.eventTypeName.copy();
        this.startAt = other.startAt == null ? null : other.startAt.copy();
        this.endAt = other.endAt == null ? null : other.endAt.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ProfileAppointmentCriteria copy() {
        return new ProfileAppointmentCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTenantId() {
        return tenantId;
    }

    public StringFilter tenantId() {
        if (tenantId == null) {
            tenantId = new StringFilter();
        }
        return tenantId;
    }

    public void setTenantId(StringFilter tenantId) {
        this.tenantId = tenantId;
    }

    public LongFilter getPublicProfileId() {
        return publicProfileId;
    }

    public LongFilter publicProfileId() {
        if (publicProfileId == null) {
            publicProfileId = new LongFilter();
        }
        return publicProfileId;
    }

    public void setPublicProfileId(LongFilter publicProfileId) {
        this.publicProfileId = publicProfileId;
    }

    public LongFilter getProfileServiceId() {
        return profileServiceId;
    }

    public LongFilter profileServiceId() {
        if (profileServiceId == null) {
            profileServiceId = new LongFilter();
        }
        return profileServiceId;
    }

    public void setProfileServiceId(LongFilter profileServiceId) {
        this.profileServiceId = profileServiceId;
    }

    public StringFilter getSource() {
        return source;
    }

    public StringFilter source() {
        if (source == null) {
            source = new StringFilter();
        }
        return source;
    }

    public void setSource(StringFilter source) {
        this.source = source;
    }

    public StringFilter getStatus() {
        return status;
    }

    public StringFilter status() {
        if (status == null) {
            status = new StringFilter();
        }
        return status;
    }

    public void setStatus(StringFilter status) {
        this.status = status;
    }

    public StringFilter getInviteeEmail() {
        return inviteeEmail;
    }

    public StringFilter inviteeEmail() {
        if (inviteeEmail == null) {
            inviteeEmail = new StringFilter();
        }
        return inviteeEmail;
    }

    public void setInviteeEmail(StringFilter inviteeEmail) {
        this.inviteeEmail = inviteeEmail;
    }

    public StringFilter getInviteeName() {
        return inviteeName;
    }

    public StringFilter inviteeName() {
        if (inviteeName == null) {
            inviteeName = new StringFilter();
        }
        return inviteeName;
    }

    public void setInviteeName(StringFilter inviteeName) {
        this.inviteeName = inviteeName;
    }

    public StringFilter getEventTypeName() {
        return eventTypeName;
    }

    public StringFilter eventTypeName() {
        if (eventTypeName == null) {
            eventTypeName = new StringFilter();
        }
        return eventTypeName;
    }

    public void setEventTypeName(StringFilter eventTypeName) {
        this.eventTypeName = eventTypeName;
    }

    public ZonedDateTimeFilter getStartAt() {
        return startAt;
    }

    public ZonedDateTimeFilter startAt() {
        if (startAt == null) {
            startAt = new ZonedDateTimeFilter();
        }
        return startAt;
    }

    public void setStartAt(ZonedDateTimeFilter startAt) {
        this.startAt = startAt;
    }

    public ZonedDateTimeFilter getEndAt() {
        return endAt;
    }

    public ZonedDateTimeFilter endAt() {
        if (endAt == null) {
            endAt = new ZonedDateTimeFilter();
        }
        return endAt;
    }

    public void setEndAt(ZonedDateTimeFilter endAt) {
        this.endAt = endAt;
    }

    public ZonedDateTimeFilter getCreatedAt() {
        return createdAt;
    }

    public ZonedDateTimeFilter createdAt() {
        if (createdAt == null) {
            createdAt = new ZonedDateTimeFilter();
        }
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTimeFilter createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTimeFilter getUpdatedAt() {
        return updatedAt;
    }

    public ZonedDateTimeFilter updatedAt() {
        if (updatedAt == null) {
            updatedAt = new ZonedDateTimeFilter();
        }
        return updatedAt;
    }

    public void setUpdatedAt(ZonedDateTimeFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ProfileAppointmentCriteria that = (ProfileAppointmentCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(publicProfileId, that.publicProfileId) &&
            Objects.equals(profileServiceId, that.profileServiceId) &&
            Objects.equals(source, that.source) &&
            Objects.equals(status, that.status) &&
            Objects.equals(inviteeEmail, that.inviteeEmail) &&
            Objects.equals(inviteeName, that.inviteeName) &&
            Objects.equals(eventTypeName, that.eventTypeName) &&
            Objects.equals(startAt, that.startAt) &&
            Objects.equals(endAt, that.endAt) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            tenantId,
            publicProfileId,
            profileServiceId,
            source,
            status,
            inviteeEmail,
            inviteeName,
            eventTypeName,
            startAt,
            endAt,
            createdAt,
            updatedAt,
            distinct
        );
    }

    @Override
    public String toString() {
        return (
            "ProfileAppointmentCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (tenantId != null ? "tenantId=" + tenantId + ", " : "") +
            (publicProfileId != null ? "publicProfileId=" + publicProfileId + ", " : "") +
            (profileServiceId != null ? "profileServiceId=" + profileServiceId + ", " : "") +
            (source != null ? "source=" + source + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (inviteeEmail != null ? "inviteeEmail=" + inviteeEmail + ", " : "") +
            (inviteeName != null ? "inviteeName=" + inviteeName + ", " : "") +
            (eventTypeName != null ? "eventTypeName=" + eventTypeName + ", " : "") +
            (startAt != null ? "startAt=" + startAt + ", " : "") +
            (endAt != null ? "endAt=" + endAt + ", " : "") +
            (createdAt != null ? "createdAt=" + createdAt + ", " : "") +
            (updatedAt != null ? "updatedAt=" + updatedAt + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}"
        );
    }
}
