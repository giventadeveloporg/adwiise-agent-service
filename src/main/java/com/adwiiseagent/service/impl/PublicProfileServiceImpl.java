package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.PublicProfile;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfilePackRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.PublicProfileService;
import com.adwiiseagent.service.dto.PublicProfileDTO;
import com.adwiiseagent.service.mapper.PublicProfileMapper;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PublicProfileServiceImpl implements PublicProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(PublicProfileServiceImpl.class);
    private static final String ENTITY_NAME = "publicProfile";
    private static final Set<String> BOOKING_PROVIDERS = Set.of("CALENDLY", "CAL_COM", "GOOGLE", "MICROSOFT", "OTHER");
    private static final Set<String> BOOKING_DISPLAY_MODES = Set.of("BUTTON", "INLINE", "POPUP");

    private final PublicProfileRepository publicProfileRepository;
    private final PublicProfileMapper publicProfileMapper;
    private final ProfilePackRepository profilePackRepository;

    public PublicProfileServiceImpl(
        PublicProfileRepository publicProfileRepository,
        PublicProfileMapper publicProfileMapper,
        ProfilePackRepository profilePackRepository
    ) {
        this.publicProfileRepository = publicProfileRepository;
        this.publicProfileMapper = publicProfileMapper;
        this.profilePackRepository = profilePackRepository;
    }

    /** Blank pack means the generic profile; any other value must be an active profile_pack code for the tenant. */
    private void normalizeProfilePack(PublicProfileDTO dto, String tenantId) {
        String code = dto.getProfilePackCode();
        if (code == null) {
            return;
        }
        code = code.trim().toUpperCase();
        if (code.isEmpty()) {
            dto.setProfilePackCode(null);
            return;
        }
        if (profilePackRepository.findActiveForTenant(code, tenantId).isEmpty()) {
            throw new BadRequestAlertException("Unknown profile pack " + code, ENTITY_NAME, "unknownprofilepack");
        }
        dto.setProfilePackCode(code);
    }

    /** Calendly and Cal.com pages can be embedded on the site; any other URL stays a plain link (null). */
    static String detectBookingProvider(String bookingUrl) {
        if (bookingUrl == null) {
            return null;
        }
        String url = bookingUrl.trim().toLowerCase(Locale.ROOT);
        if (url.contains("calendly.com/")) {
            return "CALENDLY";
        }
        if (url.contains("cal.com/")) {
            return "CAL_COM";
        }
        return null;
    }

    /**
     * Upper-cases and checks the booking fields. An empty provider stays "" so {@link #finishBooking} can clear it;
     * an empty display mode becomes null, which keeps the stored value.
     */
    private void normalizeBooking(PublicProfileDTO dto) {
        String provider = dto.getBookingProvider();
        if (provider != null) {
            provider = provider.trim().toUpperCase(Locale.ROOT);
            if (!provider.isEmpty() && !BOOKING_PROVIDERS.contains(provider)) {
                throw new BadRequestAlertException("Unknown booking provider " + provider, ENTITY_NAME, "unknownbookingprovider");
            }
            dto.setBookingProvider(provider);
        }
        String mode = dto.getBookingDisplayMode();
        if (mode != null) {
            mode = mode.trim().toUpperCase(Locale.ROOT);
            if (mode.isEmpty()) {
                mode = null;
            } else if (!BOOKING_DISPLAY_MODES.contains(mode)) {
                throw new BadRequestAlertException("Unknown booking display mode " + mode, ENTITY_NAME, "unknownbookingdisplaymode");
            }
            dto.setBookingDisplayMode(mode);
        }
    }

    /** After the DTO is applied: "" clears the provider, a provider not sent is detected from the URL, and the display mode is never empty. */
    private void finishBooking(PublicProfile entity, PublicProfileDTO dto, String storedDisplayMode) {
        if ("".equals(entity.getBookingProvider())) {
            entity.setBookingProvider(null);
        } else if (entity.getBookingProvider() == null && dto.getBookingProvider() == null) {
            entity.setBookingProvider(detectBookingProvider(entity.getBookingUrl()));
        }
        if (entity.getBookingDisplayMode() == null) {
            entity.setBookingDisplayMode(storedDisplayMode != null ? storedDisplayMode : "BUTTON");
        }
    }

    @Override
    public PublicProfileDTO save(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to save PublicProfile : {}", publicProfileDTO);
        if (publicProfileDTO.getTenantId() != null && publicProfileRepository.existsByTenantId(publicProfileDTO.getTenantId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A public profile already exists for tenantId " + publicProfileDTO.getTenantId()
            );
        }

        normalizeProfilePack(publicProfileDTO, publicProfileDTO.getTenantId());
        normalizeBooking(publicProfileDTO);
        PublicProfile publicProfile = publicProfileMapper.toEntity(publicProfileDTO);
        finishBooking(publicProfile, publicProfileDTO, null);
        if (publicProfile.getId() != null) {
            LOG.warn(
                "PublicProfile has ID {} set during create operation. Clearing ID to force sequence generation.",
                publicProfile.getId()
            );
            publicProfile.setId(null);
        }

        try {
            publicProfile = publicProfileRepository.save(publicProfile);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A public profile already exists for this tenant", ex);
        }

        return publicProfileMapper.toDto(publicProfile);
    }

    @Override
    public PublicProfileDTO update(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to update PublicProfile : {}", publicProfileDTO);
        normalizeProfilePack(publicProfileDTO, publicProfileDTO.getTenantId());
        normalizeBooking(publicProfileDTO);
        String storedDisplayMode = publicProfileDTO.getId() == null
            ? null
            : publicProfileRepository.findById(publicProfileDTO.getId()).map(PublicProfile::getBookingDisplayMode).orElse(null);
        PublicProfile publicProfile = publicProfileMapper.toEntity(publicProfileDTO);
        finishBooking(publicProfile, publicProfileDTO, storedDisplayMode);
        publicProfile = publicProfileRepository.save(publicProfile);
        return publicProfileMapper.toDto(publicProfile);
    }

    @Override
    public Optional<PublicProfileDTO> partialUpdate(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to partially update PublicProfile : {}", publicProfileDTO);

        return publicProfileRepository
            .findById(publicProfileDTO.getId())
            .map(existing -> {
                // A patch that sends "" clears the pack; the mapper skips nulls, so clear it here.
                boolean clearPack = publicProfileDTO.getProfilePackCode() != null && publicProfileDTO.getProfilePackCode().isBlank();
                normalizeProfilePack(publicProfileDTO, existing.getTenantId());
                normalizeBooking(publicProfileDTO);
                String storedDisplayMode = existing.getBookingDisplayMode();
                publicProfileMapper.partialUpdate(existing, publicProfileDTO);
                if (clearPack) {
                    existing.setProfilePackCode(null);
                }
                finishBooking(existing, publicProfileDTO, storedDisplayMode);
                return existing;
            })
            .map(publicProfileRepository::save)
            .map(publicProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PublicProfileDTO> findOne(Long id) {
        LOG.debug("Request to get PublicProfile : {}", id);
        return publicProfileRepository.findById(id).map(publicProfileMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete PublicProfile : {}", id);
        publicProfileRepository.deleteById(id);
    }
}
