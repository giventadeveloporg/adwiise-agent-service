package com.adwiiseagent.service.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.service.cache.TenantSettingsCacheInvalidation;
import com.adwiiseagent.service.payment.encryption.PaymentCredentialEncryptionService;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TenantWhatsAppCredentialsTest {

    private PaymentCredentialEncryptionService encryption;
    private TenantSettingsRepository repository;
    private TenantWhatsAppCredentials credentials;

    @BeforeEach
    void setUp() {
        encryption = mock(PaymentCredentialEncryptionService.class);
        when(encryption.encrypt(anyString())).thenAnswer(inv -> "enc(" + inv.getArgument(0) + ")");
        when(encryption.decrypt(anyString()))
            .thenAnswer(inv -> {
                String v = inv.getArgument(0);
                return v.substring(4, v.length() - 1);
            });
        repository = mock(TenantSettingsRepository.class);
        credentials = new TenantWhatsAppCredentials(encryption, repository, mock(TenantSettingsCacheInvalidation.class));
    }

    @Test
    void newTokenIsStoredOnlyEncrypted() {
        TenantSettings s = new TenantSettings();
        s.setTwilioAuthToken("old-plain");
        s.setWhatsappCredentialsVerifiedAt(ZonedDateTime.now());

        credentials.applyNewAuthToken(s, " secret-token ");

        assertThat(s.getTwilioAuthToken()).isNull();
        assertThat(s.getTwilioAuthTokenEncrypted()).isEqualTo("enc(secret-token)");
        assertThat(s.getWhatsappCredentialsVerifiedAt()).isNull();
        assertThat(credentials.authToken(s)).isEqualTo("secret-token");
    }

    @Test
    void nullKeepsAndBlankRemovesTheToken() {
        TenantSettings s = new TenantSettings();
        s.setTwilioAuthTokenEncrypted("enc(keep)");

        credentials.applyNewAuthToken(s, null);
        assertThat(s.getTwilioAuthTokenEncrypted()).isEqualTo("enc(keep)");

        credentials.applyNewAuthToken(s, "");
        assertThat(s.getTwilioAuthTokenEncrypted()).isNull();
        assertThat(credentials.authToken(s)).isNull();
    }

    @Test
    void senderModeIsNormalizedAndValidated() {
        TenantSettings s = new TenantSettings();
        credentials.applySenderMode(s, "tenant");
        assertThat(s.getWhatsappSenderMode()).isEqualTo("TENANT");
        assertThat(TenantWhatsAppCredentials.usesOwnAccount(s)).isTrue();

        credentials.applySenderMode(s, null);
        assertThat(s.getWhatsappSenderMode()).isEqualTo("TENANT");

        assertThatThrownBy(() -> credentials.applySenderMode(s, "OTHER")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void legacyPlainTokensAreEncryptedOnStartup() {
        TenantSettings legacy = new TenantSettings();
        legacy.setId(7L);
        legacy.setTwilioAuthToken("plain");
        when(repository.findAll()).thenReturn(List.of(legacy, new TenantSettings()));

        credentials.run(null);

        assertThat(legacy.getTwilioAuthToken()).isNull();
        assertThat(legacy.getTwilioAuthTokenEncrypted()).isEqualTo("enc(plain)");
        verify(repository, times(1)).save(legacy);
    }
}
