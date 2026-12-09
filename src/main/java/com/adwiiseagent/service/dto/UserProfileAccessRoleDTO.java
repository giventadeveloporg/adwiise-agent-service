package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * One {@code user_profile_access_role} row with denormalized profile fields for admin listing.
 */
public class UserProfileAccessRoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String tenantId;
    private Long userProfileId;
    private String roleCode;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;

    private String firstName;
    private String lastName;
    private String email;
    private String clerkEnvironment;
    private String clerkUserId;
    private String clerkOrgId;
    private String clerkOrgRole;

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

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getClerkEnvironment() {
        return clerkEnvironment;
    }

    public void setClerkEnvironment(String clerkEnvironment) {
        this.clerkEnvironment = clerkEnvironment;
    }

    public String getClerkUserId() {
        return clerkUserId;
    }

    public void setClerkUserId(String clerkUserId) {
        this.clerkUserId = clerkUserId;
    }

    public String getClerkOrgId() {
        return clerkOrgId;
    }

    public void setClerkOrgId(String clerkOrgId) {
        this.clerkOrgId = clerkOrgId;
    }

    public String getClerkOrgRole() {
        return clerkOrgRole;
    }

    public void setClerkOrgRole(String clerkOrgRole) {
        this.clerkOrgRole = clerkOrgRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserProfileAccessRoleDTO that)) {
            return false;
        }
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return (
            "UserProfileAccessRoleDTO{" +
            "id=" +
            id +
            ", tenantId='" +
            tenantId +
            '\'' +
            ", userProfileId=" +
            userProfileId +
            ", roleCode='" +
            roleCode +
            '\'' +
            ", email='" +
            email +
            '\'' +
            '}'
        );
    }
}
