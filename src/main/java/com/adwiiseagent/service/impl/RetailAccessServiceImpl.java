package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.RetailLocation;
import com.adwiiseagent.domain.RetailRecommendation;
import com.adwiiseagent.domain.RetailRecommendation_;
import com.adwiiseagent.domain.RetailUserLocationAssignment;
import com.adwiiseagent.domain.RetailUserRegionAssignment;
import com.adwiiseagent.domain.UserProfile;
import com.adwiiseagent.repository.RetailLocationRepository;
import com.adwiiseagent.repository.RetailUserLocationAssignmentRepository;
import com.adwiiseagent.repository.RetailUserRegionAssignmentRepository;
import com.adwiiseagent.repository.UserProfileRepository;
import com.adwiiseagent.security.AuthoritiesConstants;
import com.adwiiseagent.security.SecurityUtils;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.AccessRoleLookup;
import com.adwiiseagent.service.RetailAccessService;
import com.adwiiseagent.service.UserProfileRoleService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tech.jhipster.service.filter.LongFilter;

@Service
@Transactional(readOnly = true)
public class RetailAccessServiceImpl implements RetailAccessService {

    private static final String SERVICE_JWT_SUBJECT = "jwtadmin";

    private static final String REGIONAL_MANAGER = "RETAIL_REGIONAL_MANAGER";

    private final UserProfileRepository userProfileRepository;
    private final RetailUserLocationAssignmentRepository assignmentRepository;
    private final RetailUserRegionAssignmentRepository regionAssignmentRepository;
    private final RetailLocationRepository retailLocationRepository;
    private final AccessRoleLookup accessRoleLookup;
    private final UserProfileRoleService userProfileRoleService;

    public RetailAccessServiceImpl(
        UserProfileRepository userProfileRepository,
        RetailUserLocationAssignmentRepository assignmentRepository,
        RetailUserRegionAssignmentRepository regionAssignmentRepository,
        RetailLocationRepository retailLocationRepository,
        AccessRoleLookup accessRoleLookup,
        UserProfileRoleService userProfileRoleService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.assignmentRepository = assignmentRepository;
        this.regionAssignmentRepository = regionAssignmentRepository;
        this.retailLocationRepository = retailLocationRepository;
        this.accessRoleLookup = accessRoleLookup;
        this.userProfileRoleService = userProfileRoleService;
    }

    /** The widest location scope over all of the user's roles (ALL beats ASSIGNED beats NONE). */
    private AccessRoleLookup.Scope scopeOf(UserProfile profile) {
        AccessRoleLookup.Scope widest = AccessRoleLookup.Scope.NONE;
        for (String role : userProfileRoleService.rolesOf(profile)) {
            AccessRoleLookup.Scope scope = accessRoleLookup.locationScope(role, profile.getTenantId());
            if (scope == AccessRoleLookup.Scope.ALL) {
                return scope;
            }
            if (scope == AccessRoleLookup.Scope.ASSIGNED) {
                widest = scope;
            }
        }
        return widest;
    }

    @Override
    public boolean isUnrestrictedServiceAccess() {
        if (!SecurityUtils.isAuthenticated()) {
            return false;
        }
        if (SecurityUtils.getCurrentUserLogin().filter(SERVICE_JWT_SUBJECT::equals).isPresent()) {
            return true;
        }
        return resolveCurrentUserProfile().isEmpty() && SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN);
    }

    @Override
    public void assertModuleAccess() {
        if (isUnrestrictedServiceAccess()) {
            return;
        }
        UserProfile profile = resolveCurrentUserProfile()
            .orElseThrow(() -> denied("Retail access requires an authenticated user profile."));
        if (scopeOf(profile) == AccessRoleLookup.Scope.NONE) {
            throw denied("User does not have retail module access.");
        }
    }

    @Override
    public void assertAllLocationsScope() {
        assertModuleAccess();
        if (isUnrestrictedServiceAccess()) {
            return;
        }
        UserProfile profile = resolveCurrentUserProfile().orElseThrow(() -> denied("Retail admin role required."));
        if (scopeOf(profile) != AccessRoleLookup.Scope.ALL) {
            throw denied("Retail tenant admin role required for this action.");
        }
    }

    @Override
    public Set<Long> getAllowedLocationIdsOrNull() {
        if (isUnrestrictedServiceAccess()) {
            return null;
        }
        UserProfile profile = resolveCurrentUserProfile().orElse(null);
        if (profile == null) {
            return Collections.emptySet();
        }
        if (scopeOf(profile) == AccessRoleLookup.Scope.ALL) {
            return null;
        }
        if (scopeOf(profile) != AccessRoleLookup.Scope.ASSIGNED) {
            return Collections.emptySet();
        }
        String tenantId = TenantContext.getCurrentTenant();
        if (!StringUtils.hasText(tenantId)) {
            return Collections.emptySet();
        }
        // Directly assigned stores, plus every store in an assigned region for a regional manager.
        Set<Long> allowed = assignmentRepository
            .findByTenantIdAndUserProfileId(tenantId, profile.getId())
            .stream()
            .map(RetailUserLocationAssignment::getLocationId)
            .collect(Collectors.toCollection(HashSet::new));
        boolean regionalManager = userProfileRoleService
            .rolesOf(profile)
            .stream()
            .anyMatch(role -> REGIONAL_MANAGER.equals(normalizeRole(role)));
        if (regionalManager) {
            List<String> regions = regionAssignmentRepository
                .findByTenantIdAndUserProfileId(tenantId, profile.getId())
                .stream()
                .map(RetailUserRegionAssignment::getRegion)
                .filter(StringUtils::hasText)
                .toList();
            if (!regions.isEmpty()) {
                retailLocationRepository
                    .findByTenantIdAndRegionIn(tenantId, regions)
                    .stream()
                    .map(RetailLocation::getId)
                    .forEach(allowed::add);
            }
        }
        return allowed;
    }

    @Override
    public Long currentUserProfileIdOrNull() {
        if (isUnrestrictedServiceAccess()) {
            return null;
        }
        return resolveCurrentUserProfile().map(UserProfile::getId).orElse(null);
    }

    @Override
    public void assertLocationIdAllowed(Long locationId) {
        assertModuleAccess();
        if (locationId == null) {
            throw denied("Location id is required.");
        }
        Set<Long> allowed = getAllowedLocationIdsOrNull();
        if (allowed != null && !allowed.contains(locationId)) {
            throw denied("Access denied for retail location " + locationId);
        }
    }

    @Override
    public void assertRecommendationAccess(Long locationId) {
        assertModuleAccess();
        if (isUnrestrictedServiceAccess()) {
            return;
        }
        Set<Long> allowed = getAllowedLocationIdsOrNull();
        if (allowed == null) {
            return;
        }
        if (locationId == null) {
            if (allowed.isEmpty()) {
                throw denied("Access denied for a chain-level retail recommendation.");
            }
            return;
        }
        if (!allowed.contains(locationId)) {
            throw denied("Access denied for retail recommendation at location " + locationId);
        }
    }

    @Override
    public void restrict(LongFilter filter, Set<Long> allowed) {
        if (allowed.isEmpty()) {
            filter.setIn(List.of(-1L));
            return;
        }
        if (filter.getEquals() != null) {
            if (!allowed.contains(filter.getEquals())) {
                throw denied("Access denied for the requested location.");
            }
            return;
        }
        filter.setIn(allowed.stream().sorted().toList());
    }

    @Override
    public Specification<RetailRecommendation> recommendationSpecification() {
        if (isUnrestrictedServiceAccess()) {
            return Specification.where(null);
        }
        Set<Long> allowed = getAllowedLocationIdsOrNull();
        if (allowed == null) {
            return Specification.where(null);
        }
        if (allowed.isEmpty()) {
            return (root, query, cb) -> cb.disjunction();
        }
        return (root, query, cb) ->
            cb.or(cb.isNull(root.get(RetailRecommendation_.locationId)), root.get(RetailRecommendation_.locationId).in(allowed));
    }

    private Optional<UserProfile> resolveCurrentUserProfile() {
        Optional<String> login = SecurityUtils.getCurrentUserLogin();
        if (login.isEmpty()) {
            return Optional.empty();
        }
        String tenantId = TenantContext.getCurrentTenant();
        if (!StringUtils.hasText(tenantId)) {
            return Optional.empty();
        }
        return userProfileRepository.findByUserIdAndTenantId(login.orElseThrow(), tenantId);
    }

    private static String normalizeRole(String role) {
        return role == null ? "" : role.trim().toUpperCase();
    }

    private static AccessDeniedException denied(String message) {
        return new AccessDeniedException(message);
    }
}
