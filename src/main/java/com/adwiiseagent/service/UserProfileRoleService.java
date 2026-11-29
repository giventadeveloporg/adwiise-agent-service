package com.adwiiseagent.service;

import com.adwiiseagent.domain.UserProfile;
import com.adwiiseagent.domain.UserProfileAccessRole;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.UserProfileAccessRoleRepository;
import com.adwiiseagent.service.dto.UserProfileDTO;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Reads and writes the full set of access roles of a user profile (table user_profile_access_role).
 * {@code user_profile.user_role} is the primary role and always counts, even when a profile has no rows yet,
 * so profiles created by older code or imported data keep working.
 */
@Service
@Transactional
public class UserProfileRoleService {

    private final UserProfileAccessRoleRepository repository;
    private final AccessRoleLookup accessRoleLookup;

    public UserProfileRoleService(UserProfileAccessRoleRepository repository, AccessRoleLookup accessRoleLookup) {
        this.repository = repository;
        this.accessRoleLookup = accessRoleLookup;
    }

    public static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    /** Every role of the profile, primary role first. */
    @Transactional(readOnly = true)
    public List<String> rolesOf(UserProfile profile) {
        if (profile == null) {
            return List.of();
        }
        List<UserProfileAccessRole> rows = profile.getId() == null ? List.of() : repository.findByUserProfileId(profile.getId());
        return merge(profile.getUserRole(), rows);
    }

    /** Fill {@code userRoles} on each DTO with one query. */
    @Transactional(readOnly = true)
    public void fillRoles(Collection<UserProfileDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return;
        }
        List<Long> ids = dtos.stream().map(UserProfileDTO::getId).filter(Objects::nonNull).toList();
        Map<Long, List<UserProfileAccessRole>> byProfile = new HashMap<>();
        if (!ids.isEmpty()) {
            for (UserProfileAccessRole row : repository.findByUserProfileIdIn(ids)) {
                byProfile.computeIfAbsent(row.getUserProfileId(), k -> new ArrayList<>()).add(row);
            }
        }
        for (UserProfileDTO dto : dtos) {
            dto.setUserRoles(merge(dto.getUserRole(), byProfile.getOrDefault(dto.getId(), List.of())));
        }
    }

    /**
     * Validate a requested role list and make sure the profile's primary role is one of them.
     * Call before saving the profile. Returns the cleaned list, or null when nothing was requested.
     */
    public List<String> prepareRoles(UserProfile profile, List<String> requested) {
        if (requested == null) {
            return null;
        }
        Set<String> codes = new LinkedHashSet<>();
        for (String code : requested) {
            String normalized = normalize(code);
            if (!normalized.isEmpty()) {
                accessRoleLookup.requireAssignable(normalized, profile.getTenantId());
                codes.add(normalized);
            }
        }
        if (codes.isEmpty()) {
            throw new BadRequestAlertException("A user needs at least one role", "userProfile", "norole");
        }
        String primary = normalize(profile.getUserRole());
        if (!codes.contains(primary)) {
            primary = codes.iterator().next();
        }
        // Tenant sites only read user_role, so an admin role must be the primary one when the user has it.
        if (!accessRoleLookup.grantsAdmin(primary, profile.getTenantId())) {
            String tenantId = profile.getTenantId();
            primary = codes.stream().filter(code -> accessRoleLookup.grantsAdmin(code, tenantId)).findFirst().orElse(primary);
        }
        profile.setUserRole(primary);
        return new ArrayList<>(codes);
    }

    /** Replace all role rows of a saved profile with {@code codes} (as returned by {@link #prepareRoles}). */
    public void replaceRoles(UserProfile profile, List<String> codes) {
        repository.deleteByUserProfileId(profile.getId());
        List<UserProfileAccessRole> rows = codes
            .stream()
            .map(code -> new UserProfileAccessRole(profile.getTenantId(), profile.getId(), code))
            .toList();
        repository.saveAll(rows);
    }

    /**
     * The primary role was changed by code that sets a single role (sign-up, organization sync, the admin role
     * endpoint). Swap the old primary row for the new one and keep any other roles.
     */
    public void syncPrimaryRole(UserProfile profile, String previousRole) {
        if (profile.getId() == null) {
            return;
        }
        String next = normalize(profile.getUserRole());
        String previous = normalize(previousRole);
        if (next.equals(previous)) {
            return;
        }
        if (!previous.isEmpty()) {
            repository.deleteByUserProfileIdAndRoleCode(profile.getId(), previous);
        }
        if (!next.isEmpty() && repository.findByUserProfileId(profile.getId()).stream().noneMatch(r -> next.equals(r.getRoleCode()))) {
            repository.save(new UserProfileAccessRole(profile.getTenantId(), profile.getId(), next));
        }
    }

    private static List<String> merge(String primaryRole, List<UserProfileAccessRole> rows) {
        Set<String> codes = new LinkedHashSet<>();
        String primary = normalize(primaryRole);
        if (StringUtils.hasText(primary)) {
            codes.add(primary);
        }
        for (UserProfileAccessRole row : rows) {
            String code = normalize(row.getRoleCode());
            if (!code.isEmpty()) {
                codes.add(code);
            }
        }
        return new ArrayList<>(codes);
    }
}
