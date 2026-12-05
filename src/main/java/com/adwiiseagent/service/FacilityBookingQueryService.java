package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.domain.FacilityBooking_;
import com.adwiiseagent.repository.FacilityBookingRepository;
import com.adwiiseagent.service.criteria.FacilityBookingCriteria;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import com.adwiiseagent.service.mapper.FacilityBookingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

@Service
@Transactional(readOnly = true)
public class FacilityBookingQueryService extends QueryService<FacilityBooking> {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBookingQueryService.class);
    private final FacilityBookingRepository repository;
    private final FacilityBookingMapper mapper;

    public FacilityBookingQueryService(FacilityBookingRepository repository, FacilityBookingMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<FacilityBookingDTO> findByCriteria(FacilityBookingCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        return repository.findAll(createSpecification(criteria), page).map(mapper::toDto);
    }

    public long countByCriteria(FacilityBookingCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<FacilityBooking> createSpecification(FacilityBookingCriteria criteria) {
        Specification<FacilityBooking> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityBooking_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityBooking_.tenantId) : null,
                    criteria.getFacilitySpaceId() != null
                        ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityBooking_.facilitySpaceId)
                        : null,
                    criteria.getRatePlanId() != null
                        ? buildRangeSpecification(criteria.getRatePlanId(), FacilityBooking_.ratePlanId)
                        : null,
                    criteria.getRequesterEmail() != null
                        ? buildStringSpecification(criteria.getRequesterEmail(), FacilityBooking_.requesterEmail)
                        : null,
                    criteria.getStatus() != null ? buildStringSpecification(criteria.getStatus(), FacilityBooking_.status) : null,
                    criteria.getStartAt() != null ? buildRangeSpecification(criteria.getStartAt(), FacilityBooking_.startAt) : null,
                    criteria.getEndAt() != null ? buildRangeSpecification(criteria.getEndAt(), FacilityBooking_.endAt) : null,
                    criteria.getStripePaymentIntentId() != null
                        ? buildStringSpecification(criteria.getStripePaymentIntentId(), FacilityBooking_.stripePaymentIntentId)
                        : null,
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null
                );
        }
        return specification;
    }
}
