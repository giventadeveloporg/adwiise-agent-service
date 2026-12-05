const fs = require('fs');
const path = require('path');
const base =
  'F:/project_workspace/adwiise-agent-service/src/main/java/com/adwiiseagent';

function write(rel, content) {
  const full = path.join(base, rel);
  fs.mkdirSync(path.dirname(full), { recursive: true });
  fs.writeFileSync(full, content);
  console.log('Wrote', rel);
}

const entities = [
  {
    name: 'FacilitySpace',
    table: 'facility_space',
    entityName: 'facilitySpace',
    path: 'facility-spaces',
    dtoFields: `
    private Long id;
    @NotNull @Size(max = 255) private String tenantId;
    @NotNull @Size(max = 255) private String name;
    @NotNull @Size(max = 128) private String slug;
    private String description;
    private Integer capacity;
    @Size(max = 1024) private String addressText;
    private String imageUrlsJson;
    private Boolean isActive;
    private Boolean isPublic;
    private Integer sortOrder;
    private Long schoolFacilityId;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;`,
    getters: [
      ['Long', 'Id', 'id'],
      ['String', 'TenantId', 'tenantId'],
      ['String', 'Name', 'name'],
      ['String', 'Slug', 'slug'],
      ['String', 'Description', 'description'],
      ['Integer', 'Capacity', 'capacity'],
      ['String', 'AddressText', 'addressText'],
      ['String', 'ImageUrlsJson', 'imageUrlsJson'],
      ['Boolean', 'IsActive', 'isActive'],
      ['Boolean', 'IsPublic', 'isPublic'],
      ['Integer', 'SortOrder', 'sortOrder'],
      ['Long', 'SchoolFacilityId', 'schoolFacilityId'],
      ['ZonedDateTime', 'CreatedAt', 'createdAt'],
      ['ZonedDateTime', 'UpdatedAt', 'updatedAt'],
    ],
    criteria: [
      ['LongFilter', 'id'],
      ['StringFilter', 'tenantId'],
      ['StringFilter', 'name'],
      ['StringFilter', 'slug'],
      ['IntegerFilter', 'capacity'],
      ['BooleanFilter', 'isActive'],
      ['BooleanFilter', 'isPublic'],
      ['IntegerFilter', 'sortOrder'],
      ['LongFilter', 'schoolFacilityId'],
    ],
    querySpec: [
      `criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilitySpace_.id) : null`,
      `criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilitySpace_.tenantId) : null`,
      `criteria.getName() != null ? buildStringSpecification(criteria.getName(), FacilitySpace_.name) : null`,
      `criteria.getSlug() != null ? buildStringSpecification(criteria.getSlug(), FacilitySpace_.slug) : null`,
      `criteria.getCapacity() != null ? buildRangeSpecification(criteria.getCapacity(), FacilitySpace_.capacity) : null`,
      `criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), FacilitySpace_.isActive) : null`,
      `criteria.getIsPublic() != null ? buildSpecification(criteria.getIsPublic(), FacilitySpace_.isPublic) : null`,
      `criteria.getSortOrder() != null ? buildRangeSpecification(criteria.getSortOrder(), FacilitySpace_.sortOrder) : null`,
      `criteria.getSchoolFacilityId() != null ? buildRangeSpecification(criteria.getSchoolFacilityId(), FacilitySpace_.schoolFacilityId) : null`,
    ],
    imports: 'import java.time.ZonedDateTime;\n',
  },
  {
    name: 'FacilityRatePlan',
    table: 'facility_rate_plan',
    entityName: 'facilityRatePlan',
    path: 'facility-rate-plans',
    dtoFields: `
    private Long id;
    @NotNull @Size(max = 255) private String tenantId;
    @NotNull private Long facilitySpaceId;
    @NotNull @Size(max = 32) private String rateType;
    @NotNull private BigDecimal amount;
    @NotNull @Size(max = 3) private String currency;
    private BigDecimal minHours;
    @NotNull private BigDecimal depositAmount;
    private Boolean isActive;
    @Size(max = 255) private String label;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;`,
    getters: [
      ['Long', 'Id', 'id'],
      ['String', 'TenantId', 'tenantId'],
      ['Long', 'FacilitySpaceId', 'facilitySpaceId'],
      ['String', 'RateType', 'rateType'],
      ['BigDecimal', 'Amount', 'amount'],
      ['String', 'Currency', 'currency'],
      ['BigDecimal', 'MinHours', 'minHours'],
      ['BigDecimal', 'DepositAmount', 'depositAmount'],
      ['Boolean', 'IsActive', 'isActive'],
      ['String', 'Label', 'label'],
      ['ZonedDateTime', 'CreatedAt', 'createdAt'],
      ['ZonedDateTime', 'UpdatedAt', 'updatedAt'],
    ],
    criteria: [
      ['LongFilter', 'id'],
      ['StringFilter', 'tenantId'],
      ['LongFilter', 'facilitySpaceId'],
      ['StringFilter', 'rateType'],
      ['BooleanFilter', 'isActive'],
    ],
    querySpec: [
      `criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityRatePlan_.id) : null`,
      `criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityRatePlan_.tenantId) : null`,
      `criteria.getFacilitySpaceId() != null ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityRatePlan_.facilitySpaceId) : null`,
      `criteria.getRateType() != null ? buildStringSpecification(criteria.getRateType(), FacilityRatePlan_.rateType) : null`,
      `criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), FacilityRatePlan_.isActive) : null`,
    ],
    imports: 'import java.math.BigDecimal;\nimport java.time.ZonedDateTime;\n',
  },
  {
    name: 'FacilityBlackout',
    table: 'facility_blackout',
    entityName: 'facilityBlackout',
    path: 'facility-blackouts',
    dtoFields: `
    private Long id;
    @NotNull @Size(max = 255) private String tenantId;
    private Long facilitySpaceId;
    @NotNull private ZonedDateTime startAt;
    @NotNull private ZonedDateTime endAt;
    @Size(max = 1024) private String reason;
    private Boolean allDay;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;`,
    getters: [
      ['Long', 'Id', 'id'],
      ['String', 'TenantId', 'tenantId'],
      ['Long', 'FacilitySpaceId', 'facilitySpaceId'],
      ['ZonedDateTime', 'StartAt', 'startAt'],
      ['ZonedDateTime', 'EndAt', 'endAt'],
      ['String', 'Reason', 'reason'],
      ['Boolean', 'AllDay', 'allDay'],
      ['ZonedDateTime', 'CreatedAt', 'createdAt'],
      ['ZonedDateTime', 'UpdatedAt', 'updatedAt'],
    ],
    criteria: [
      ['LongFilter', 'id'],
      ['StringFilter', 'tenantId'],
      ['LongFilter', 'facilitySpaceId'],
      ['ZonedDateTimeFilter', 'startAt'],
      ['ZonedDateTimeFilter', 'endAt'],
      ['BooleanFilter', 'allDay'],
    ],
    querySpec: [
      `criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityBlackout_.id) : null`,
      `criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityBlackout_.tenantId) : null`,
      `criteria.getFacilitySpaceId() != null ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityBlackout_.facilitySpaceId) : null`,
      `criteria.getStartAt() != null ? buildRangeSpecification(criteria.getStartAt(), FacilityBlackout_.startAt) : null`,
      `criteria.getEndAt() != null ? buildRangeSpecification(criteria.getEndAt(), FacilityBlackout_.endAt) : null`,
      `criteria.getAllDay() != null ? buildSpecification(criteria.getAllDay(), FacilityBlackout_.allDay) : null`,
    ],
    imports: 'import java.time.ZonedDateTime;\n',
  },
  {
    name: 'FacilityBooking',
    table: 'facility_booking',
    entityName: 'facilityBooking',
    path: 'facility-bookings',
    dtoFields: `
    private Long id;
    @NotNull @Size(max = 255) private String tenantId;
    @NotNull private Long facilitySpaceId;
    private Long ratePlanId;
    @NotNull @Size(max = 255) private String requesterName;
    @NotNull @Size(max = 255) private String requesterEmail;
    @Size(max = 64) private String requesterPhone;
    @Size(max = 255) private String organizationName;
    @Size(max = 1024) private String purpose;
    @NotNull private ZonedDateTime startAt;
    @NotNull private ZonedDateTime endAt;
    @NotNull @Size(max = 32) private String status;
    @NotNull private BigDecimal quotedAmount;
    @NotNull private BigDecimal depositAmount;
    @NotNull @Size(max = 3) private String currency;
    @Size(max = 255) private String stripePaymentIntentId;
    @Size(max = 255) private String stripeChargeId;
    private String adminNotes;
    private Long userProfileId;
    private String answersJson;
    private ZonedDateTime depositDueAt;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;`,
    getters: [
      ['Long', 'Id', 'id'],
      ['String', 'TenantId', 'tenantId'],
      ['Long', 'FacilitySpaceId', 'facilitySpaceId'],
      ['Long', 'RatePlanId', 'ratePlanId'],
      ['String', 'RequesterName', 'requesterName'],
      ['String', 'RequesterEmail', 'requesterEmail'],
      ['String', 'RequesterPhone', 'requesterPhone'],
      ['String', 'OrganizationName', 'organizationName'],
      ['String', 'Purpose', 'purpose'],
      ['ZonedDateTime', 'StartAt', 'startAt'],
      ['ZonedDateTime', 'EndAt', 'endAt'],
      ['String', 'Status', 'status'],
      ['BigDecimal', 'QuotedAmount', 'quotedAmount'],
      ['BigDecimal', 'DepositAmount', 'depositAmount'],
      ['String', 'Currency', 'currency'],
      ['String', 'StripePaymentIntentId', 'stripePaymentIntentId'],
      ['String', 'StripeChargeId', 'stripeChargeId'],
      ['String', 'AdminNotes', 'adminNotes'],
      ['Long', 'UserProfileId', 'userProfileId'],
      ['String', 'AnswersJson', 'answersJson'],
      ['ZonedDateTime', 'DepositDueAt', 'depositDueAt'],
      ['ZonedDateTime', 'CreatedAt', 'createdAt'],
      ['ZonedDateTime', 'UpdatedAt', 'updatedAt'],
    ],
    criteria: [
      ['LongFilter', 'id'],
      ['StringFilter', 'tenantId'],
      ['LongFilter', 'facilitySpaceId'],
      ['LongFilter', 'ratePlanId'],
      ['StringFilter', 'requesterEmail'],
      ['StringFilter', 'status'],
      ['ZonedDateTimeFilter', 'startAt'],
      ['ZonedDateTimeFilter', 'endAt'],
      ['StringFilter', 'stripePaymentIntentId'],
    ],
    querySpec: [
      `criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityBooking_.id) : null`,
      `criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityBooking_.tenantId) : null`,
      `criteria.getFacilitySpaceId() != null ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityBooking_.facilitySpaceId) : null`,
      `criteria.getRatePlanId() != null ? buildRangeSpecification(criteria.getRatePlanId(), FacilityBooking_.ratePlanId) : null`,
      `criteria.getRequesterEmail() != null ? buildStringSpecification(criteria.getRequesterEmail(), FacilityBooking_.requesterEmail) : null`,
      `criteria.getStatus() != null ? buildStringSpecification(criteria.getStatus(), FacilityBooking_.status) : null`,
      `criteria.getStartAt() != null ? buildRangeSpecification(criteria.getStartAt(), FacilityBooking_.startAt) : null`,
      `criteria.getEndAt() != null ? buildRangeSpecification(criteria.getEndAt(), FacilityBooking_.endAt) : null`,
      `criteria.getStripePaymentIntentId() != null ? buildStringSpecification(criteria.getStripePaymentIntentId(), FacilityBooking_.stripePaymentIntentId) : null`,
    ],
    imports: 'import java.math.BigDecimal;\nimport java.time.ZonedDateTime;\n',
  },
];

function genGetters(getters) {
  return getters
    .map(
      ([type, Name, field]) => `
    public ${type} get${Name}() { return ${field}; }
    public void set${Name}(${type} ${field}) { this.${field} = ${field}; }`
    )
    .join('');
}

for (const e of entities) {
  // Repository
  write(
    `repository/${e.name}Repository.java`,
    `package com.adwiiseagent.repository;

import com.adwiiseagent.domain.${e.name};
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ${e.name}Repository extends JpaRepository<${e.name}, Long>, JpaSpecificationExecutor<${e.name}> {}
`
  );

  // DTO
  write(
    `service/dto/${e.name}DTO.java`,
    `package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
${e.imports}
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ${e.name}DTO implements Serializable {
    private static final long serialVersionUID = 1L;
${e.dtoFields}
${genGetters(e.getters)}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ${e.name}DTO)) return false;
        ${e.name}DTO that = (${e.name}DTO) o;
        return Objects.equals(id, that.id);
    }
    @Override
    public int hashCode() { return Objects.hashCode(id); }
    @Override
    public String toString() { return "${e.name}DTO{id=" + id + "}"; }
}
`
  );

  // Mapper
  write(
    `service/mapper/${e.name}Mapper.java`,
    `package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.${e.name};
import com.adwiiseagent.service.dto.${e.name}DTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ${e.name}Mapper extends EntityMapper<${e.name}DTO, ${e.name}> {}
`
  );

  // Service interface
  write(
    `service/${e.name}Service.java`,
    `package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.${e.name}DTO;
import java.util.Optional;

public interface ${e.name}Service {
    ${e.name}DTO save(${e.name}DTO dto);
    ${e.name}DTO update(${e.name}DTO dto);
    Optional<${e.name}DTO> partialUpdate(${e.name}DTO dto);
    Optional<${e.name}DTO> findOne(Long id);
    void delete(Long id);
}
`
  );

  // Service impl
  write(
    `service/impl/${e.name}ServiceImpl.java`,
    `package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.${e.name};
import com.adwiiseagent.repository.${e.name}Repository;
import com.adwiiseagent.service.${e.name}Service;
import com.adwiiseagent.service.dto.${e.name}DTO;
import com.adwiiseagent.service.mapper.${e.name}Mapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ${e.name}ServiceImpl implements ${e.name}Service {
    private static final Logger LOG = LoggerFactory.getLogger(${e.name}ServiceImpl.class);
    private final ${e.name}Repository repository;
    private final ${e.name}Mapper mapper;

    public ${e.name}ServiceImpl(${e.name}Repository repository, ${e.name}Mapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public ${e.name}DTO save(${e.name}DTO dto) {
        LOG.debug("Request to save ${e.name} : {}", dto);
        ${e.name} entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public ${e.name}DTO update(${e.name}DTO dto) {
        LOG.debug("Request to update ${e.name} : {}", dto);
        ${e.name} entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<${e.name}DTO> partialUpdate(${e.name}DTO dto) {
        LOG.debug("Request to partially update ${e.name} : {}", dto);
        return repository.findById(dto.getId())
            .map(existing -> { mapper.partialUpdate(existing, dto); return existing; })
            .map(repository::save)
            .map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<${e.name}DTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
`
  );

  // Criteria
  const critFields = e.criteria
    .map(([t, f]) => `    private ${t} ${f};`)
    .join('\n');
  const critGetters = e.criteria
    .map(([t, f]) => {
      const Name = f.charAt(0).toUpperCase() + f.slice(1);
      return `
    public ${t} get${Name}() { return ${f}; }
    public Optional<${t}> optional${Name}() { return Optional.ofNullable(${f}); }
    public void set${Name}(${t} ${f}) { this.${f} = ${f}; }`;
    })
    .join('');
  const critCopy = e.criteria
    .map(([t, f]) => {
      const Name = f.charAt(0).toUpperCase() + f.slice(1);
      return `        this.${f} = other.optional${Name}().map(${t}::copy).orElse(null);`;
    })
    .join('\n');

  write(
    `service/criteria/${e.name}Criteria.java`,
    `package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ${e.name}Criteria implements Serializable, Criteria {
    private static final long serialVersionUID = 1L;
${critFields}
    private Boolean distinct;

    public ${e.name}Criteria() {}

    public ${e.name}Criteria(${e.name}Criteria other) {
${critCopy}
        this.distinct = other.distinct;
    }

    @Override
    public ${e.name}Criteria copy() { return new ${e.name}Criteria(this); }
${critGetters}
    public Boolean getDistinct() { return distinct; }
    public void setDistinct(Boolean distinct) { this.distinct = distinct; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ${e.name}Criteria)) return false;
        return Objects.equals(id, ((${e.name}Criteria) o).id);
    }
    @Override
    public int hashCode() { return Objects.hash(id); }
}
`
  );

  // QueryService
  write(
    `service/${e.name}QueryService.java`,
    `package com.adwiiseagent.service;

import com.adwiiseagent.domain.${e.name};
import com.adwiiseagent.domain.${e.name}_;
import com.adwiiseagent.repository.${e.name}Repository;
import com.adwiiseagent.service.criteria.${e.name}Criteria;
import com.adwiiseagent.service.dto.${e.name}DTO;
import com.adwiiseagent.service.mapper.${e.name}Mapper;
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
public class ${e.name}QueryService extends QueryService<${e.name}> {
    private static final Logger LOG = LoggerFactory.getLogger(${e.name}QueryService.class);
    private final ${e.name}Repository repository;
    private final ${e.name}Mapper mapper;

    public ${e.name}QueryService(${e.name}Repository repository, ${e.name}Mapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<${e.name}DTO> findByCriteria(${e.name}Criteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        return repository.findAll(createSpecification(criteria), page).map(mapper::toDto);
    }

    public long countByCriteria(${e.name}Criteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<${e.name}> createSpecification(${e.name}Criteria criteria) {
        Specification<${e.name}> specification = Specification.where(null);
        if (criteria != null) {
            specification = Specification.allOf(
${e.querySpec.map((s) => '                ' + s + ',').join('\n')}
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null
            );
        }
        return specification;
    }
}
`
  );

  // Resource (basic CRUD)
  write(
    `web/rest/${e.name}Resource.java`,
    `package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.${e.name}Repository;
import com.adwiiseagent.service.${e.name}QueryService;
import com.adwiiseagent.service.${e.name}Service;
import com.adwiiseagent.service.criteria.${e.name}Criteria;
import com.adwiiseagent.service.dto.${e.name}DTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

@RestController
@RequestMapping("/api/${e.path}")
public class ${e.name}Resource {
    private static final Logger LOG = LoggerFactory.getLogger(${e.name}Resource.class);
    private static final String ENTITY_NAME = "${e.entityName}";

    @Value("\${jhipster.clientApp.name}")
    private String applicationName;

    private final ${e.name}Service service;
    private final ${e.name}Repository repository;
    private final ${e.name}QueryService queryService;

    public ${e.name}Resource(${e.name}Service service, ${e.name}Repository repository, ${e.name}QueryService queryService) {
        this.service = service;
        this.repository = repository;
        this.queryService = queryService;
    }

    @PostMapping("")
    public ResponseEntity<${e.name}DTO> create(@Valid @RequestBody ${e.name}DTO dto) throws URISyntaxException {
        LOG.debug("REST request to save ${e.name} : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new ${e.entityName} cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (dto.getTenantId() == null || dto.getTenantId().isBlank()) {
            throw new BadRequestAlertException("tenantId is required", ENTITY_NAME, "tenantidrequired");
        }
        dto = service.save(dto);
        return ResponseEntity.created(new URI("/api/${e.path}/" + dto.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<${e.name}DTO> update(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ${e.name}DTO dto
    ) {
        if (dto.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, dto.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!repository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        dto = service.update(dto);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<${e.name}DTO> partialUpdate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ${e.name}DTO dto
    ) {
        if (dto.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, dto.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!repository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        Optional<${e.name}DTO> result = service.partialUpdate(dto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<${e.name}DTO>> getAll(
        ${e.name}Criteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        Page<${e.name}DTO> page = queryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count(${e.name}Criteria criteria) {
        return ResponseEntity.ok().body(queryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<${e.name}DTO> get(@PathVariable("id") Long id) {
        return ResponseUtil.wrapOrNotFound(service.findOne(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
`
  );
}

console.log('CRUD generation complete');
