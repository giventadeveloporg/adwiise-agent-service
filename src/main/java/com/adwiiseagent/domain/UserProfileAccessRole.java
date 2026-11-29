package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * One access role held by a user profile. A profile can hold several (for example GAS_STATION_ADMIN and
 * RETAIL_OWNER). {@link UserProfile#getUserRole()} stays the primary role and is always one of these rows.
 */
@Entity
@Table(name = "user_profile_access_role")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserProfileAccessRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "userProfileAccessRoleSeq")
    @SequenceGenerator(name = "userProfileAccessRoleSeq", sequenceName = "public.user_profile_access_role_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "tenant_id", length = 255)
    private String tenantId;

    @NotNull
    @Column(name = "user_profile_id", nullable = false)
    private Long userProfileId;

    @NotNull
    @Size(max = 64)
    @Column(name = "role_code", length = 64, nullable = false)
    private String roleCode;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    public UserProfileAccessRole() {}

    public UserProfileAccessRole(String tenantId, Long userProfileId, String roleCode) {
        ZonedDateTime now = ZonedDateTime.now();
        this.tenantId = tenantId;
        this.userProfileId = userProfileId;
        this.roleCode = roleCode;
        this.createdAt = now;
        this.updatedAt = now;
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

    public Long getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(Long userProfileId) {
        this.userProfileId = userProfileId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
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
}
