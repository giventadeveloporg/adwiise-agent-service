package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityManualPaymentRequest;
import com.adwiiseagent.domain.FacilityManualPaymentRequest_;
import com.adwiiseagent.repository.FacilityManualPaymentRequestRepository;
import com.adwiiseagent.service.criteria.FacilityManualPaymentRequestCriteria;
import com.adwiiseagent.service.dto.FacilityManualPaymentRequestDTO;
import com.adwiiseagent.service.mapper.FacilityManualPaymentRequestMapper;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tech.jhipster.service.QueryService;

@Service
@Transactional(readOnly = true)
public class FacilityManualPaymentRequestQueryService extends QueryService<FacilityManualPaymentRequest> {

    private final Logger log = LoggerFactory.getLogger(FacilityManualPaymentRequestQueryService.class);

    private final FacilityManualPaymentRequestRepository repository;
    private final FacilityManualPaymentRequestMapper mapper;

    public FacilityManualPaymentRequestQueryService(
        FacilityManualPaymentRequestRepository repository,
        FacilityManualPaymentRequestMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<FacilityManualPaymentRequestDTO> findByCriteria(FacilityManualPaymentRequestCriteria criteria, Pageable page) {
        log.debug("find facility MP by criteria : {}, page: {}", criteria, page);
        final Specification<FacilityManualPaymentRequest> specification = createSpecification(criteria);
        return repository.findAll(specification, page).map(mapper::toDto);
    }

    public long countByCriteria(FacilityManualPaymentRequestCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<FacilityManualPaymentRequest> createSpecification(FacilityManualPaymentRequestCriteria criteria) {
        Specification<FacilityManualPaymentRequest> specification = Specification.where(null);
        if (criteria == null) {
            return specification;
        }
        if (criteria.getDistinct() != null) {
            specification = specification.and(distinct(criteria.getDistinct()));
        }
        if (criteria.getId() != null) {
            specification = specification.and(buildRangeSpecification(criteria.getId(), FacilityManualPaymentRequest_.id));
        }
        if (criteria.getTenantId() != null) {
            specification = specification.and(buildStringSpecification(criteria.getTenantId(), FacilityManualPaymentRequest_.tenantId));
        }
        if (criteria.getFacilitySpaceId() != null) {
            specification =
                specification.and(buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityManualPaymentRequest_.facilitySpaceId));
        }
        if (criteria.getFacilityBookingId() != null) {
            specification =
                specification.and(
                    buildRangeSpecification(criteria.getFacilityBookingId(), FacilityManualPaymentRequest_.facilityBookingId)
                );
        }
        if (criteria.getRequesterEmail() != null) {
            specification =
                specification.and(buildStringSpecification(criteria.getRequesterEmail(), FacilityManualPaymentRequest_.requesterEmail));
        }
        if (criteria.getAmountDue() != null) {
            specification = specification.and(buildRangeSpecification(criteria.getAmountDue(), FacilityManualPaymentRequest_.amountDue));
        }
        if (criteria.getPaymentMethodType() != null) {
            specification =
                specification.and(buildSpecification(criteria.getPaymentMethodType(), FacilityManualPaymentRequest_.paymentMethodType));
        }
        if (criteria.getStatus() != null) {
            specification = specification.and(buildSpecification(criteria.getStatus(), FacilityManualPaymentRequest_.status));
        }
        if (criteria.getCreatedAt() != null) {
            specification = specification.and(buildRangeSpecification(criteria.getCreatedAt(), FacilityManualPaymentRequest_.createdAt));
        }
        if (criteria.getUpdatedAt() != null) {
            specification = specification.and(buildRangeSpecification(criteria.getUpdatedAt(), FacilityManualPaymentRequest_.updatedAt));
        }
        if (criteria.getSearch() != null && StringUtils.hasText(criteria.getSearch().getContains())) {
            String term = criteria.getSearch().getContains().trim().toLowerCase();
            specification =
                specification.and((root, query, cb) -> {
                    List<jakarta.persistence.criteria.Predicate> preds = new ArrayList<>();
                    preds.add(cb.like(cb.lower(root.get(FacilityManualPaymentRequest_.requesterEmail)), "%" + term + "%"));
                    preds.add(cb.like(cb.lower(root.get(FacilityManualPaymentRequest_.requesterFirstName)), "%" + term + "%"));
                    preds.add(cb.like(cb.lower(root.get(FacilityManualPaymentRequest_.requesterLastName)), "%" + term + "%"));
                    preds.add(cb.like(cb.lower(root.get(FacilityManualPaymentRequest_.paymentHandle)), "%" + term + "%"));
                    preds.add(cb.like(cb.lower(root.get(FacilityManualPaymentRequest_.buyerNotes)), "%" + term + "%"));
                    if (term.chars().allMatch(Character::isDigit)) {
                        try {
                            preds.add(cb.equal(root.get(FacilityManualPaymentRequest_.id), Long.parseLong(term)));
                        } catch (NumberFormatException ignored) {
                            // ignore
                        }
                    }
                    return cb.or(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
                });
        }
        return specification;
    }
}
