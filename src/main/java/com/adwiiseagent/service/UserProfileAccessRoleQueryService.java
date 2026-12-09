package com.adwiiseagent.service;

import com.adwiiseagent.domain.UserProfile;
import com.adwiiseagent.domain.UserProfileAccessRole;
import com.adwiiseagent.repository.UserProfileAccessRoleRepository;
import com.adwiiseagent.repository.UserProfileRepository;
import com.adwiiseagent.service.criteria.AttributeSpecifications;
import com.adwiiseagent.service.criteria.UserProfileAccessRoleCriteria;
import com.adwiiseagent.service.dto.UserProfileAccessRoleDTO;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tech.jhipster.service.QueryService;
import tech.jhipster.service.filter.StringFilter;

@Service
@Transactional(readOnly = true)
public class UserProfileAccessRoleQueryService extends QueryService<UserProfileAccessRole> {

    private final UserProfileAccessRoleRepository repository;
    private final UserProfileRepository userProfileRepository;

    public UserProfileAccessRoleQueryService(UserProfileAccessRoleRepository repository, UserProfileRepository userProfileRepository) {
        this.repository = repository;
        this.userProfileRepository = userProfileRepository;
    }

    public Page<UserProfileAccessRoleDTO> findByCriteria(UserProfileAccessRoleCriteria criteria, Pageable pageable) {
        Page<UserProfileAccessRole> page = repository.findAll(createSpecification(criteria), pageable);
        Map<Long, UserProfile> profilesById = loadProfiles(page.getContent());
        return page.map(row -> toDto(row, profilesById.get(row.getUserProfileId())));
    }

    public long countByCriteria(UserProfileAccessRoleCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    private Map<Long, UserProfile> loadProfiles(List<UserProfileAccessRole> rows) {
        Set<Long> ids = rows.stream().map(UserProfileAccessRole::getUserProfileId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, UserProfile> byId = new HashMap<>();
        for (UserProfile profile : userProfileRepository.findAllById(ids)) {
            byId.put(profile.getId(), profile);
        }
        return byId;
    }

    private UserProfileAccessRoleDTO toDto(UserProfileAccessRole row, UserProfile profile) {
        UserProfileAccessRoleDTO dto = new UserProfileAccessRoleDTO();
        dto.setId(row.getId());
        dto.setTenantId(row.getTenantId());
        dto.setUserProfileId(row.getUserProfileId());
        dto.setRoleCode(row.getRoleCode());
        dto.setCreatedAt(row.getCreatedAt());
        dto.setUpdatedAt(row.getUpdatedAt());
        if (profile != null) {
            dto.setFirstName(profile.getFirstName());
            dto.setLastName(profile.getLastName());
            dto.setEmail(profile.getEmail());
            dto.setClerkEnvironment(profile.getClerkEnvironment());
            dto.setClerkUserId(profile.getClerkUserId() != null ? profile.getClerkUserId() : profile.getUserId());
            dto.setClerkOrgId(profile.getClerkOrgId());
            dto.setClerkOrgRole(profile.getClerkOrgRole());
        }
        return dto;
    }

    protected Specification<UserProfileAccessRole> createSpecification(UserProfileAccessRoleCriteria criteria) {
        if (criteria == null) {
            return Specification.where(null);
        }
        return Specification.allOf(
            Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
            criteria.getId() != null ? AttributeSpecifications.longEquals("id", criteria.getId()) : null,
            criteria.getTenantId() != null ? AttributeSpecifications.stringMatch("tenantId", criteria.getTenantId()) : null,
            criteria.getUserProfileId() != null ? AttributeSpecifications.longEquals("userProfileId", criteria.getUserProfileId()) : null,
            criteria.getRoleCode() != null ? AttributeSpecifications.stringMatch("roleCode", criteria.getRoleCode()) : null,
            profileFieldSpec("firstName", criteria.getFirstName()),
            profileFieldSpec("lastName", criteria.getLastName()),
            profileFieldSpec("email", criteria.getEmail()),
            profileFieldSpec("clerkEnvironment", criteria.getClerkEnvironment()),
            profileClerkUserIdSpec(criteria.getClerkUserId()),
            searchSpec(criteria.getSearch())
        );
    }

    private Specification<UserProfileAccessRole> profileFieldSpec(String attribute, StringFilter filter) {
        if (filter == null) {
            return null;
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<UserProfile> profile = sub.from(UserProfile.class);
            sub.select(profile.get("id"));
            Predicate link = cb.equal(profile.get("id"), root.get("userProfileId"));
            Predicate match = AttributeSpecifications.<UserProfile>stringMatch(attribute, filter).toPredicate(profile, query, cb);
            if (match == null) {
                return cb.conjunction();
            }
            sub.where(cb.and(link, match));
            return cb.exists(sub);
        };
    }

    /** Matches clerkUserId or legacy userId on the profile. */
    private Specification<UserProfileAccessRole> profileClerkUserIdSpec(StringFilter filter) {
        if (filter == null) {
            return null;
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<UserProfile> profile = sub.from(UserProfile.class);
            sub.select(profile.get("id"));
            Predicate link = cb.equal(profile.get("id"), root.get("userProfileId"));
            Predicate match;
            if (filter.getEquals() != null) {
                match =
                    cb.or(cb.equal(profile.get("clerkUserId"), filter.getEquals()), cb.equal(profile.get("userId"), filter.getEquals()));
            } else if (filter.getContains() != null) {
                String pattern = "%" + filter.getContains().toLowerCase() + "%";
                match = cb.or(cb.like(cb.lower(profile.get("clerkUserId")), pattern), cb.like(cb.lower(profile.get("userId")), pattern));
            } else if (filter.getIn() != null && !filter.getIn().isEmpty()) {
                match = cb.or(profile.get("clerkUserId").in(filter.getIn()), profile.get("userId").in(filter.getIn()));
            } else if (filter.getSpecified() != null) {
                match =
                    Boolean.TRUE.equals(filter.getSpecified())
                        ? cb.or(cb.isNotNull(profile.get("clerkUserId")), cb.isNotNull(profile.get("userId")))
                        : cb.and(cb.isNull(profile.get("clerkUserId")), cb.isNull(profile.get("userId")));
            } else {
                return cb.conjunction();
            }
            sub.where(cb.and(link, match));
            return cb.exists(sub);
        };
    }

    private Specification<UserProfileAccessRole> searchSpec(StringFilter search) {
        if (search == null || !StringUtils.hasText(search.getContains())) {
            return null;
        }
        String pattern = "%" + search.getContains().toLowerCase() + "%";
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<UserProfile> profile = sub.from(UserProfile.class);
            sub.select(profile.get("id"));
            Predicate link = cb.equal(profile.get("id"), root.get("userProfileId"));
            Predicate profileMatch = cb.or(
                cb.like(cb.lower(profile.get("firstName")), pattern),
                cb.like(cb.lower(profile.get("lastName")), pattern),
                cb.like(cb.lower(profile.get("email")), pattern),
                cb.like(cb.lower(profile.get("clerkUserId")), pattern),
                cb.like(cb.lower(profile.get("userId")), pattern)
            );
            sub.where(cb.and(link, profileMatch));
            Predicate roleMatch = cb.like(cb.lower(root.get("roleCode")), pattern);
            return cb.or(cb.exists(sub), roleMatch);
        };
    }
}
