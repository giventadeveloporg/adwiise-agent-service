package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.UserProfile;
import com.adwiiseagent.domain.enumeration.UserRoleType;
import com.adwiiseagent.domain.enumeration.UserStatusType;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.UserProfileRepository;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.AccessRoleLookup;
import com.adwiiseagent.service.EmailSubscriptionTokenService;
import com.adwiiseagent.service.UserProfileRoleService;
import com.adwiiseagent.service.UserProfileService;
import com.adwiiseagent.service.dto.UserProfileDTO;
import com.adwiiseagent.service.mapper.UserProfileMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing
 * {@link com.adwiiseagent.domain.UserProfile}.
 */
@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {

    private final Logger log = LoggerFactory.getLogger(UserProfileServiceImpl.class);

    private final UserProfileRepository userProfileRepository;

    private final UserProfileMapper userProfileMapper;

    private final EmailSubscriptionTokenService emailSubscriptionTokenService;

    private final AccessRoleLookup accessRoleLookup;

    private final UserProfileRoleService userProfileRoleService;

    public UserProfileServiceImpl(
        UserProfileRepository userProfileRepository,
        UserProfileMapper userProfileMapper,
        EmailSubscriptionTokenService emailSubscriptionTokenService,
        AccessRoleLookup accessRoleLookup,
        UserProfileRoleService userProfileRoleService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.userProfileMapper = userProfileMapper;
        this.emailSubscriptionTokenService = emailSubscriptionTokenService;
        this.accessRoleLookup = accessRoleLookup;
        this.userProfileRoleService = userProfileRoleService;
    }

    /** Save the role rows after the profile row is saved, then return the DTO with its full role list. */
    private UserProfileDTO saveRolesAndMap(UserProfile saved, List<String> requestedRoles, String previousRole) {
        if (requestedRoles != null) {
            userProfileRoleService.replaceRoles(saved, requestedRoles);
        } else {
            userProfileRoleService.syncPrimaryRole(saved, previousRole);
        }
        UserProfileDTO dto = userProfileMapper.toDto(saved);
        dto.setUserRoles(userProfileRoleService.rolesOf(saved));
        return dto;
    }

    @Override
    @CacheEvict(value = { "userProfiles", "userProfilesByUserId", "userProfilesByEmail" }, allEntries = true)
    public UserProfileDTO save(UserProfileDTO userProfileDTO) {
        log.debug("Request to save UserProfile : {}", userProfileDTO);
        UserProfile userProfile = userProfileMapper.toEntity(userProfileDTO);
        String previousRole = null;

        // Check if this is a new user (no ID) and if a user with the same tenantId and userId already exists
        // This prevents duplicate key constraint violations on the unique constraint ux_user_profile__tenant_user
        // A null tenantId needs its own lookup: the unique constraint does not cover it.
        if (userProfile.getId() == null && userProfile.getUserId() != null) {
            Optional<UserProfile> existingUserProfile = userProfile.getTenantId() != null
                ? userProfileRepository.findByUserIdAndTenantId(userProfile.getUserId(), userProfile.getTenantId())
                : userProfileRepository.findFirstByUserIdAndTenantIdIsNullOrderByIdAsc(userProfile.getUserId());
            if (existingUserProfile.isPresent()) {
                log.debug(
                    "Found existing UserProfile with tenantId={} and userId={}, updating instead of inserting",
                    userProfile.getTenantId(),
                    userProfile.getUserId()
                );
                UserProfile existing = existingUserProfile.orElseThrow();
                previousRole = existing.getUserRole();
                // Merge data from DTO into existing entity
                userProfileMapper.partialUpdate(existing, userProfileDTO);
                userProfile = existing;
            }
        }

        if (userProfile.getUserRole() == null || userProfile.getUserRole().isBlank()) {
            userProfile.setUserRole(UserRoleType.MEMBER.name());
        }
        List<String> requestedRoles = userProfileRoleService.prepareRoles(userProfile, userProfileDTO.getUserRoles());
        accessRoleLookup.requireAssignable(userProfile.getUserRole(), userProfile.getTenantId());

        if (userProfile.getUserStatus() == null) {
            userProfile.setUserStatus(UserStatusType.PENDING_APPROVAL.name()); // Set a default status
        }

        // Normalize email (trim and convert empty strings to NULL to satisfy database constraint)
        normalizeEmail(userProfile);

        // Set email subscription to true for new users with email (only if this is a truly new user)
        if (userProfile.getId() == null && userProfile.getEmail() != null && !userProfile.getEmail().trim().isEmpty()) {
            userProfile.setIsEmailSubscribed(true);
            log.debug("Set isEmailSubscribed to true for new user with email: {}", userProfile.getEmail());
        }

        // Generate JWT token for email subscription
        generateEmailSubscriptionTokenIfNeeded(userProfile);

        userProfile = userProfileRepository.save(userProfile);
        return saveRolesAndMap(userProfile, requestedRoles, previousRole);
    }

    @Override
    @CacheEvict(value = { "userProfiles", "userProfilesByUserId", "userProfilesByEmail" }, allEntries = true)
    public UserProfileDTO update(UserProfileDTO userProfileDTO) {
        log.debug("Request to update UserProfile : {}", userProfileDTO);
        String previousRole = userProfileDTO.getId() == null
            ? null
            : userProfileRepository.findById(userProfileDTO.getId()).map(UserProfile::getUserRole).orElse(null);
        UserProfile userProfile = userProfileMapper.toEntity(userProfileDTO);

        normalizeEmail(userProfile);
        if (userProfile.getUserRole() == null || userProfile.getUserRole().isBlank()) {
            userProfile.setUserRole(UserRoleType.MEMBER.name());
        }
        List<String> requestedRoles = userProfileRoleService.prepareRoles(userProfile, userProfileDTO.getUserRoles());
        accessRoleLookup.requireAssignable(userProfile.getUserRole(), userProfile.getTenantId());

        // Generate JWT token for email subscription
        generateEmailSubscriptionTokenIfNeeded(userProfile);

        userProfile = userProfileRepository.save(userProfile);
        return saveRolesAndMap(userProfile, requestedRoles, previousRole);
    }

    @Override
    public Optional<UserProfileDTO> partialUpdate(UserProfileDTO userProfileDTO) {
        log.debug("Request to partially update UserProfile : {}", userProfileDTO);

        Optional<UserProfile> found = userProfileRepository.findById(userProfileDTO.getId());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        UserProfile existingUserProfile = found.orElseThrow();
        String previousRole = existingUserProfile.getUserRole();
        userProfileMapper.partialUpdate(existingUserProfile, userProfileDTO);

        // Normalize email (trim and convert empty strings to NULL to satisfy database constraint)
        normalizeEmail(existingUserProfile);

        generateEmailSubscriptionTokenIfNeeded(existingUserProfile);
        List<String> requestedRoles = userProfileRoleService.prepareRoles(existingUserProfile, userProfileDTO.getUserRoles());
        if (existingUserProfile.getUserRole() != null && !existingUserProfile.getUserRole().isBlank()) {
            accessRoleLookup.requireAssignable(existingUserProfile.getUserRole(), existingUserProfile.getTenantId());
        }

        UserProfile saved = userProfileRepository.save(existingUserProfile);
        return Optional.of(saveRolesAndMap(saved, requestedRoles, previousRole));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserProfiles");
        return userProfileRepository.findAll(pageable).map(userProfileMapper::toDto);
    }

    /**
     * Get all the userProfiles where UserSubscription is {@code null}.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<UserProfileDTO> findAllWhereUserSubscriptionIsNull() {
        log.debug("Request to get all userProfiles where UserSubscription is null");
        return StreamSupport
            .stream(userProfileRepository.findAll().spliterator(), false)
            .filter(userProfile -> userProfile.getUserSubscription() == null)
            .map(userProfileMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    // Not cached: tenant/identity lookups must always read the database.
    public Optional<UserProfileDTO> findOne(Long id) {
        log.debug("Request to get UserProfile : {}", id);
        return userProfileRepository
            .findById(id)
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(profile -> {
                UserProfileDTO dto = userProfileMapper.toDto(profile);
                dto.setUserRoles(userProfileRoleService.rolesOf(profile));
                return dto;
            });
    }

    @Override
    @CacheEvict(value = { "userProfiles", "userProfilesByUserId", "userProfilesByEmail" }, allEntries = true)
    public void delete(Long id) {
        log.debug("Request to delete UserProfile : {}", id);
        userProfileRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    // Not cached: tenant/identity lookups must always read the database.
    public Optional<UserProfileDTO> findByUserId(String userId) {
        log.debug("Request to get UserProfile by user ID : {}", userId);

        // Get current tenant ID from context
        String tenantId = TenantContext.getCurrentTenant();

        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException(
                "Tenant context is required to load a user profile by user id. " +
                "Send X-Tenant-ID header, tenant query parameter, or tenant_id JWT claim.",
                "userProfile",
                "tenantrequired"
            );
        }

        log.debug("Finding user profile with tenant filter: userId={}, tenantId={}", userId, tenantId);
        return userProfileRepository
            .findByUserIdAndTenantId(userId, tenantId)
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(userProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    // Not cached: tenant/identity lookups must always read the database.
    public Optional<UserProfileDTO> findByEmail(String email) {
        log.debug("Request to get UserProfile by email : {}", email);
        return userProfileRepository
            .findAllByEmailOrderByIdAsc(email)
            .stream()
            .findFirst()
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(userProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileDTO> findAllByEmail(String email) {
        log.debug("Request to get UserProfiles by email : {}", email);
        return userProfileRepository
            .findAllByEmailOrderByIdAsc(email)
            .stream()
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(userProfileMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Optional<UserProfileDTO> findByEmailAndTenantId(String email, String tenantId) {
        log.debug("Request to get UserProfile by email {} and tenantId {}", email, tenantId);
        return userProfileRepository
            .findAllByEmailAndTenantIdOrderByIdAsc(email, tenantId)
            .stream()
            .findFirst()
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(userProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileDTO> findAllByEmailAndTenantId(String email, String tenantId) {
        log.debug("Request to get UserProfiles by email {} and tenantId {}", email, tenantId);
        return userProfileRepository
            .findAllByEmailAndTenantIdOrderByIdAsc(email, tenantId)
            .stream()
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(userProfileMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String getUnsubscribeTokenByEmailAndTenantId(String email, String tenantId) {
        log.debug("Request to get unsubscribe token by email {} and tenantId {}", email, tenantId);
        return userProfileRepository
            .findAllByEmailAndTenantIdOrderByIdAsc(email, tenantId)
            .stream()
            .findFirst()
            .map(this::refreshEmailSubscriptionTokenIfNeeded)
            .map(UserProfile::getEmailSubscriptionToken)
            .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findSubscribedEmailsByTenantId(String tenantId) {
        log.debug("Request to get all subscribed emails for tenantId {}", tenantId);
        return userProfileRepository.findSubscribedEmailsByTenantId(tenantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileDTO> findSubscribedUsersByTenantIdWithPagination(String tenantId, int limit, int offset) {
        log.debug("Request to get subscribed users for tenantId {} with limit {} and offset {}", tenantId, limit, offset);
        Pageable pageable = PageRequest.of(offset / limit, limit);
        Page<UserProfile> page = userProfileRepository.findSubscribedUsersByTenantIdWithPagination(tenantId, pageable);
        return page.getContent().stream().map(userProfileMapper::toDto).collect(Collectors.toList());
    }

    @Override
    /**
     * Used by the excel bulk upload template to insert multiple users at the same
     * time in the user profile table
     * Also makes sure to insert only users with a combination of the tenant ID and
     * the email
     * that don't already exist in the table
     * column names tenant_id and email.
     */
    public List<UserProfileDTO> saveBulkUploadUsers(List<UserProfileDTO> userProfileDTOs) {
        log.debug("Request to save bulk upload users : {}", userProfileDTOs.size());

        // Filter out users with email and tenant ID combination that already exist in
        // the database
        List<UserProfileDTO> filteredUsers = userProfileDTOs
            .stream()
            .filter(userProfileDTO -> {
                if (userProfileDTO.getEmail() == null || userProfileDTO.getEmail().trim().isEmpty()) {
                    return false; // Skip users without email
                }
                if (userProfileDTO.getTenantId() == null || userProfileDTO.getTenantId().trim().isEmpty()) {
                    return false; // Skip users without tenant ID
                }
                return userProfileRepository
                    .findAllByEmailAndTenantIdOrderByIdAsc(userProfileDTO.getEmail(), userProfileDTO.getTenantId())
                    .isEmpty();
            })
            .collect(Collectors.toList());

        log.debug(
            "Filtered {} users to {} after removing existing email and tenant ID combinations",
            userProfileDTOs.size(),
            filteredUsers.size()
        );

        // Map each DTO to a domain/entity object
        List<UserProfile> domainList = filteredUsers
            .stream()
            .map(userProfileMapper::toEntity)
            .peek(userProfile -> {
                // Normalize email (trim and convert empty strings to NULL to satisfy database constraint)
                normalizeEmail(userProfile);

                if (userProfile.getUserRole() == null) {
                    userProfile.setUserRole(UserRoleType.MEMBER.name()); // Set a default role
                }
                if (userProfile.getUserStatus() == null) {
                    userProfile.setUserStatus(UserStatusType.PENDING_APPROVAL.name()); // Set a default status
                }
                // Set email subscription to true for bulk uploaded users with email
                if (userProfile.getEmail() != null && !userProfile.getEmail().trim().isEmpty()) {
                    userProfile.setIsEmailSubscribed(true);
                }
                // Generate JWT token for email subscription
                generateEmailSubscriptionTokenIfNeeded(userProfile);
            })
            .collect(Collectors.toList());

        // Save all domain objects in the repository
        List<UserProfile> saved = userProfileRepository.saveAll(domainList);

        // Map saved entities back to DTOs
        return saved.stream().map(userProfileMapper::toDto).collect(Collectors.toList());
    }

    /**
     * Helper method to normalize email field.
     * Trims whitespace and converts empty/blank strings to NULL to satisfy database constraint.
     * The check_email_format constraint requires email to be NULL or match a regex pattern.
     *
     * @param userProfile the user profile entity
     */
    private void normalizeEmail(UserProfile userProfile) {
        if (userProfile != null) {
            userProfile.setEmail(UserProfile.normalizeEmail(userProfile.getEmail()));
        }
    }

    /**
     * Helper method to generate JWT token for email subscription if needed.
     * Generates a new token if the user has an email and tenantId, and the current
     * token is null or empty.
     *
     * @param userProfile the user profile entity
     */
    private void generateEmailSubscriptionTokenIfNeeded(UserProfile userProfile) {
        if (
            userProfile != null &&
            userProfile.getEmail() != null &&
            !userProfile.getEmail().trim().isEmpty() &&
            userProfile.getTenantId() != null &&
            !userProfile.getTenantId().trim().isEmpty()
        ) {
            // Always generate a new token on insert/update operations
            try {
                String token = emailSubscriptionTokenService.generateEmailSubscriptionToken(
                    userProfile.getEmail(),
                    userProfile.getTenantId(),
                    userProfile.getUserId()
                );
                userProfile.setEmailSubscriptionToken(token);
                userProfile.setIsEmailSubscriptionTokenUsed(false); // Reset token usage flag
                log.debug("Generated new email subscription token for user with email: {}", userProfile.getEmail());
            } catch (Exception e) {
                log.error("Failed to generate email subscription token for user with email: {}", userProfile.getEmail(), e);
                // Don't fail the operation if token generation fails
            }
        }
    }

    /**
     * Helper method to refresh email subscription token if it's null or empty
     * during GET operations.
     * This method checks if a token needs to be generated and updates the record if
     * necessary.
     *
     * @param userProfile the user profile entity to check and potentially update
     * @return the updated UserProfile entity if token was refreshed, or the
     *         original entity if no update was needed
     */
    private UserProfile refreshEmailSubscriptionTokenIfNeeded(UserProfile userProfile) {
        if (
            userProfile != null &&
            userProfile.getEmail() != null &&
            !userProfile.getEmail().trim().isEmpty() &&
            userProfile.getTenantId() != null &&
            !userProfile.getTenantId().trim().isEmpty() &&
            (userProfile.getEmailSubscriptionToken() == null || userProfile.getEmailSubscriptionToken().trim().isEmpty())
        ) {
            try {
                String token = emailSubscriptionTokenService.generateEmailSubscriptionToken(
                    userProfile.getEmail(),
                    userProfile.getTenantId(),
                    userProfile.getUserId()
                );
                userProfile.setEmailSubscriptionToken(token);
                userProfile.setIsEmailSubscriptionTokenUsed(false); // Reset token usage flag

                // Save the updated record
                userProfile = userProfileRepository.save(userProfile);
                log.debug("Refreshed email subscription token for user with email: {}", userProfile.getEmail());
            } catch (Exception e) {
                log.error("Failed to refresh email subscription token for user with email: {}", userProfile.getEmail(), e);
                // Don't fail the operation if token generation fails
            }
        }
        return userProfile;
    }
}
