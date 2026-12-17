package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.adwiiseagent.domain.TenantContact} entity.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantContactCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;
    private StringFilter tenantId;
    private StringFilter departmentName;
    private StringFilter contactType;
    private StringFilter email;
    private StringFilter phone;
    private BooleanFilter isPublic;
    private BooleanFilter isActive;
    private IntegerFilter priorityRanking;
    private Boolean distinct;

    public TenantContactCriteria() {}

    public TenantContactCriteria(TenantContactCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.departmentName = other.departmentName == null ? null : other.departmentName.copy();
        this.contactType = other.contactType == null ? null : other.contactType.copy();
        this.email = other.email == null ? null : other.email.copy();
        this.phone = other.phone == null ? null : other.phone.copy();
        this.isPublic = other.isPublic == null ? null : other.isPublic.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.priorityRanking = other.priorityRanking == null ? null : other.priorityRanking.copy();
        this.distinct = other.distinct;
    }

    @Override
    public TenantContactCriteria copy() {
        return new TenantContactCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTenantId() {
        return tenantId;
    }

    public void setTenantId(StringFilter tenantId) {
        this.tenantId = tenantId;
    }

    public StringFilter getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(StringFilter departmentName) {
        this.departmentName = departmentName;
    }

    public StringFilter getContactType() {
        return contactType;
    }

    public void setContactType(StringFilter contactType) {
        this.contactType = contactType;
    }

    public StringFilter getEmail() {
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public StringFilter getPhone() {
        return phone;
    }

    public void setPhone(StringFilter phone) {
        this.phone = phone;
    }

    public BooleanFilter getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(BooleanFilter isPublic) {
        this.isPublic = isPublic;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public IntegerFilter getPriorityRanking() {
        return priorityRanking;
    }

    public void setPriorityRanking(IntegerFilter priorityRanking) {
        this.priorityRanking = priorityRanking;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TenantContactCriteria that = (TenantContactCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(departmentName, that.departmentName) &&
            Objects.equals(contactType, that.contactType) &&
            Objects.equals(email, that.email) &&
            Objects.equals(phone, that.phone) &&
            Objects.equals(isPublic, that.isPublic) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(priorityRanking, that.priorityRanking) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, departmentName, contactType, email, phone, isPublic, isActive, priorityRanking, distinct);
    }
}
