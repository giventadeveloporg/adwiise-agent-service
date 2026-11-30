package com.adwiiseagent.service.whatsapp;

import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.service.cache.TenantSettingsCacheInvalidation;
import com.adwiiseagent.service.payment.encryption.PaymentCredentialEncryptionService;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * A tenant's own Twilio credentials for WhatsApp.
 * <p>
 * The auth token is stored only encrypted (AES-256-GCM, same master key as payment and Calendly credentials:
 * {@code application.payment.encryption.key} / PAYMENT_ENCRYPTION_KEY, kept in AWS Secrets Manager on AWS).
 * The API never returns it. On startup any token still in the legacy plain {@code twilio_auth_token} column is
 * encrypted and the plain value cleared.
 */
@Component
public class TenantWhatsAppCredentials implements ApplicationRunner {

    public static final String MODE_PLATFORM = "PLATFORM";
    public static final String MODE_TENANT = "TENANT";

    private static final Logger LOG = LoggerFactory.getLogger(TenantWhatsAppCredentials.class);

    private final PaymentCredentialEncryptionService encryptionService;
    private final TenantSettingsRepository tenantSettingsRepository;
    private final TenantSettingsCacheInvalidation cacheInvalidation;

    public TenantWhatsAppCredentials(
        PaymentCredentialEncryptionService encryptionService,
        TenantSettingsRepository tenantSettingsRepository,
        TenantSettingsCacheInvalidation cacheInvalidation
    ) {
        this.encryptionService = encryptionService;
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.cacheInvalidation = cacheInvalidation;
    }

    /**
     * Applies a token sent by a client: null keeps the saved token, blank removes it, anything else is
     * encrypted. A new or removed token clears the verified time.
     */
    public void applyNewAuthToken(TenantSettings settings, String newToken) {
        if (newToken == null) {
            return;
        }
        String trimmed = newToken.trim();
        settings.setTwilioAuthToken(null);
        settings.setTwilioAuthTokenEncrypted(trimmed.isEmpty() ? null : encryptionService.encrypt(trimmed));
        settings.setWhatsappCredentialsVerifiedAt(null);
    }

    /** PLATFORM or TENANT. Unknown or missing values keep the current mode (PLATFORM for a new row). */
    public void applySenderMode(TenantSettings settings, String requested) {
        String mode = requested == null ? null : requested.trim().toUpperCase(Locale.ROOT);
        if (MODE_PLATFORM.equals(mode) || MODE_TENANT.equals(mode)) {
            if (!mode.equals(settings.getWhatsappSenderMode())) {
                settings.setWhatsappCredentialsVerifiedAt(null);
            }
            settings.setWhatsappSenderMode(mode);
        } else if (requested != null && !requested.isBlank()) {
            throw new IllegalArgumentException("whatsappSenderMode must be PLATFORM or TENANT");
        }
        if (settings.getWhatsappSenderMode() == null) {
            settings.setWhatsappSenderMode(MODE_PLATFORM);
        }
    }

    /** The decrypted token, the legacy plain token, or null. */
    public String authToken(TenantSettings settings) {
        String encrypted = settings.getTwilioAuthTokenEncrypted();
        if (encrypted != null && !encrypted.isBlank()) {
            return encryptionService.decrypt(encrypted);
        }
        String legacy = settings.getTwilioAuthToken();
        return legacy == null || legacy.isBlank() ? null : legacy.trim();
    }

    public static boolean usesOwnAccount(TenantSettings settings) {
        return MODE_TENANT.equalsIgnoreCase(settings.getWhatsappSenderMode());
    }

    /** Encrypts tokens still stored in plain text (rows written before this change). */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            for (TenantSettings settings : tenantSettingsRepository.findAll()) {
                String legacy = settings.getTwilioAuthToken();
                if (legacy == null || legacy.isBlank()) {
                    continue;
                }
                if (settings.getTwilioAuthTokenEncrypted() == null || settings.getTwilioAuthTokenEncrypted().isBlank()) {
                    settings.setTwilioAuthTokenEncrypted(encryptionService.encrypt(legacy.trim()));
                }
                settings.setTwilioAuthToken(null);
                tenantSettingsRepository.save(settings);
                cacheInvalidation.evictForTenantSettingsId(settings.getId());
                LOG.info("Encrypted the legacy Twilio auth token of tenant {}", settings.getTenantId());
            }
        } catch (Exception e) {
            // Missing PAYMENT_ENCRYPTION_KEY must not stop the service; the plain token keeps working until it is set.
            LOG.warn("Could not encrypt legacy Twilio auth tokens: {}", e.getMessage());
        }
    }
}
