package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.LongFilter;
import tech.jhipster.service.filter.StringFilter;

/**
 * Filtering options for {@code GET /api/user-profile-access-roles}.
 */
@ParameterObject
public class UserProfileAccessRoleCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private Boolean distinct;
    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter userProfileId;
    private StringFilter roleCode;
    private StringFilter firstName;
    private StringFilter lastName;
    private StringFilter email;
    private StringFilter clerkEnvironment;
    private StringFilter clerkUserId;
    /** Matched against firstName, lastName, email, roleCode, clerkUserId. */
    private StringFilter search;

    public UserProfileAccessRoleCriteria() {}

    public UserProfileAccessRoleCriteria(UserProfileAccessRoleCriteria other) {
        this.distinct = other.distinct;
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.tenantId = other.optionalTenantId().map(StringFilter::copy).orElse(null);
        this.userProfileId = other.optionalUserProfileId().map(LongFilter::copy).orElse(null);
        this.roleCode = other.optionalRoleCode().map(StringFilter::copy).orElse(null);
        this.firstName = other.optionalFirstName().map(StringFilter::copy).orElse(null);
        this.lastName = other.optionalLastName().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.clerkEnvironment = other.optionalClerkEnvironment().map(StringFilter::copy).orElse(null);
        this.clerkUserId = other.optionalClerkUserId().map(StringFilter::copy).orElse(null);
        this.search = other.optionalSearch().map(StringFilter::copy).orElse(null);
    }

    @Override
    public UserProfileAccessRoleCriteria copy() {
        return new UserProfileAccessRoleCriteria(this);
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTenantId() {
        return tenantId;
    }

    public Optional<StringFilter> optionalTenantId() {
        return Optional.ofNullable(tenantId);
    }

    public StringFilter tenantId() {
        if (tenantId == null) {
            setTenantId(new StringFilter());
        }
        return tenantId;
    }

    public void setTenantId(StringFilter tenantId) {
        this.tenantId = tenantId;
    }

    public LongFilter getUserProfileId() {
        return userProfileId;
    }

    public Optional<LongFilter> optionalUserProfileId() {
        return Optional.ofNullable(userProfileId);
    }

    public LongFilter userProfileId() {
        if (userProfileId == null) {
            setUserProfileId(new LongFilter());
        }
        return userProfileId;
    }

    public void setUserProfileId(LongFilter userProfileId) {
        this.userProfileId = userProfileId;
    }

    public StringFilter getRoleCode() {
        return roleCode;
    }

    public Optional<StringFilter> optionalRoleCode() {
        return Optional.ofNullable(roleCode);
    }

    public StringFilter roleCode() {
        if (roleCode == null) {
            setRoleCode(new StringFilter());
        }
        return roleCode;
    }

    public void setRoleCode(StringFilter roleCode) {
        this.roleCode = roleCode;
    }

    public StringFilter getFirstName() {
        return firstName;
    }

    public Optional<StringFilter> optionalFirstName() {
        return Optional.ofNullable(firstName);
    }

    public StringFilter firstName() {
        if (firstName == null) {
            setFirstName(new StringFilter());
        }
        return firstName;
    }

    public void setFirstName(StringFilter firstName) {
        this.firstName = firstName;
    }

    public StringFilter getLastName() {
        return lastName;
    }

    public Optional<StringFilter> optionalLastName() {
        return Optional.ofNullable(lastName);
    }

    public StringFilter lastName() {
        if (lastName == null) {
            setLastName(new StringFilter());
        }
        return lastName;
    }

    public void setLastName(StringFilter lastName) {
        this.lastName = lastName;
    }

    public StringFilter getEmail() {
        return email;
    }

    public Optional<StringFilter> optionalEmail() {
        return Optional.ofNullable(email);
    }

    public StringFilter email() {
        if (email == null) {
            setEmail(new StringFilter());
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public StringFilter getClerkEnvironment() {
        return clerkEnvironment;
    }

    public Optional<StringFilter> optionalClerkEnvironment() {
        return Optional.ofNullable(clerkEnvironment);
    }

    public StringFilter clerkEnvironment() {
        if (clerkEnvironment == null) {
            setClerkEnvironment(new StringFilter());
        }
        return clerkEnvironment;
    }

    public void setClerkEnvironment(StringFilter clerkEnvironment) {
        this.clerkEnvironment = clerkEnvironment;
    }

    public StringFilter getClerkUserId() {
        return clerkUserId;
    }

    public Optional<StringFilter> optionalClerkUserId() {
        return Optional.ofNullable(clerkUserId);
    }

    public StringFilter clerkUserId() {
        if (clerkUserId == null) {
            setClerkUserId(new StringFilter());
        }
        return clerkUserId;
    }

    public void setClerkUserId(StringFilter clerkUserId) {
        this.clerkUserId = clerkUserId;
    }

    public StringFilter getSearch() {
        return search;
    }

    public Optional<StringFilter> optionalSearch() {
        return Optional.ofNullable(search);
    }

    public StringFilter search() {
        if (search == null) {
            setSearch(new StringFilter());
        }
        return search;
    }

    public void setSearch(StringFilter search) {
        this.search = search;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserProfileAccessRoleCriteria that)) {
            return false;
        }
        return (
            Objects.equals(distinct, that.distinct) &&
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(userProfileId, that.userProfileId) &&
            Objects.equals(roleCode, that.roleCode) &&
            Objects.equals(firstName, that.firstName) &&
            Objects.equals(lastName, that.lastName) &&
            Objects.equals(email, that.email) &&
            Objects.equals(clerkEnvironment, that.clerkEnvironment) &&
            Objects.equals(clerkUserId, that.clerkUserId) &&
            Objects.equals(search, that.search)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            distinct,
            id,
            tenantId,
            userProfileId,
            roleCode,
            firstName,
            lastName,
            email,
            clerkEnvironment,
            clerkUserId,
            search
        );
    }
}
