package com.adwiiseagent.service.util;

import com.adwiiseagent.domain.TenantOrganization;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.domain.TenantVcard;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates RFC 2426 (vCard 3.0) payloads with CRLF line endings and safe escaping,
 * falling back from {@link TenantVcard} to {@link TenantOrganization} and {@link TenantSettings}.
 */
public final class VcardGenerator {

    private static final String CRLF = "\r\n";
    private static final DateTimeFormatter REV_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    private VcardGenerator() {}

    public static String generate(TenantVcard vcard, TenantOrganization org, TenantSettings settings) {
        String firstName = firstNonBlank(vcard.getFirstName());
        String lastName = firstNonBlank(vcard.getLastName());
        String orgName = firstNonBlank(vcard.getOrganizationName(), org != null ? org.getOrganizationName() : null);
        String contactPerson = org != null ? firstNonBlank(org.getContactPersonName()) : null;

        if (firstName == null && lastName == null && contactPerson != null) {
            String[] parts = contactPerson.split("\\s+", 2);
            firstName = parts[0];
            lastName = parts.length > 1 ? parts[1] : null;
        }

        String joinedName = joinNonBlank(" ", firstName, lastName);
        String displayName = firstNonBlank(vcard.getDisplayName(), joinedName, orgName, "Contact");

        String jobTitle = firstNonBlank(vcard.getJobTitle());
        String department = firstNonBlank(vcard.getDepartment());

        String workPhone = firstNonBlank(
            vcard.getWorkPhone(),
            org != null ? org.getContactPhone() : null,
            settings != null ? settings.getPhoneNumber() : null
        );
        String mobilePhone = firstNonBlank(vcard.getMobilePhone());

        String email = firstNonBlank(
            vcard.getEmail(),
            org != null ? org.getContactEmail() : null,
            settings != null ? settings.getEmail() : null
        );

        String websiteUrl = firstNonBlank(vcard.getWebsiteUrl(), org != null ? org.getWebsiteUrl() : null);

        String addr1 = firstNonBlank(
            vcard.getAddressLine1(),
            org != null ? org.getAddressLine1() : null,
            settings != null ? settings.getAddressLine1() : null
        );
        String addr2 = firstNonBlank(
            vcard.getAddressLine2(),
            org != null ? org.getAddressLine2() : null,
            settings != null ? settings.getAddressLine2() : null
        );
        String city = firstNonBlank(vcard.getCity(), org != null ? org.getCity() : null, settings != null ? settings.getCity() : null);
        String state = firstNonBlank(
            vcard.getStateProvince(),
            org != null ? org.getStateProvince() : null,
            settings != null ? settings.getStateProvince() : null
        );
        String zip = firstNonBlank(
            vcard.getZipCode(),
            org != null ? org.getZipCode() : null,
            settings != null ? settings.getZipCode() : null
        );
        String country = firstNonBlank(
            vcard.getCountry(),
            org != null ? org.getCountry() : null,
            settings != null ? settings.getCountry() : null
        );

        String photoUrl = firstNonBlank(
            vcard.getPhotoUrl(),
            org != null ? org.getLogoUrl() : null,
            settings != null ? settings.getLogoImageUrl() : null
        );

        String note = firstNonBlank(vcard.getNote(), org != null ? org.getDescription() : null);

        StringBuilder sb = new StringBuilder(512);
        sb.append("BEGIN:VCARD").append(CRLF);
        sb.append("VERSION:3.0").append(CRLF);
        sb.append("N:").append(escape(lastName)).append(';').append(escape(firstName)).append(";;;").append(CRLF);
        sb.append("FN:").append(escape(displayName)).append(CRLF);

        if (orgName != null) {
            sb.append("ORG:").append(escape(orgName));
            if (department != null) {
                sb.append(';').append(escape(department));
            }
            sb.append(CRLF);
        }
        if (jobTitle != null) {
            sb.append("TITLE:").append(escape(jobTitle)).append(CRLF);
        }
        if (workPhone != null) {
            sb.append("TEL;TYPE=WORK,VOICE:").append(sanitizeSingleLine(workPhone)).append(CRLF);
        }
        if (mobilePhone != null) {
            sb.append("TEL;TYPE=CELL,VOICE:").append(sanitizeSingleLine(mobilePhone)).append(CRLF);
        }
        if (email != null) {
            sb.append("EMAIL;TYPE=PREF,INTERNET:").append(sanitizeSingleLine(email)).append(CRLF);
        }
        if (websiteUrl != null) {
            sb.append("URL;TYPE=WORK:").append(sanitizeSingleLine(websiteUrl)).append(CRLF);
        }

        if (firstNonBlank(addr1, addr2, city, state, zip, country) != null) {
            // ADR format: PO Box;Extended;Street;Locality;Region;PostalCode;Country
            sb
                .append("ADR;TYPE=WORK:;;")
                .append(escape(joinNonBlank(", ", addr1, addr2)))
                .append(';')
                .append(escape(city))
                .append(';')
                .append(escape(state))
                .append(';')
                .append(escape(zip))
                .append(';')
                .append(escape(country))
                .append(CRLF);
        }

        if (photoUrl != null) {
            sb.append("PHOTO;VALUE=URI:").append(sanitizeSingleLine(photoUrl)).append(CRLF);
        }

        if (Boolean.TRUE.equals(vcard.getIncludeSocialLinks()) && settings != null) {
            appendSocial(sb, "linkedin", settings.getLinkedinUrl());
            appendSocial(sb, "facebook", settings.getFacebookUrl());
            appendSocial(sb, "instagram", settings.getInstagramUrl());
            appendSocial(sb, "twitter", settings.getTwitterUrl());
            appendSocial(sb, "youtube", settings.getYoutubeUrl());
            appendSocial(sb, "tiktok", settings.getTiktokUrl());
            appendSocial(sb, "whatsapp", settings.getWhatsappUrl());
        }

        if (note != null) {
            sb.append("NOTE:").append(escape(note)).append(CRLF);
        }

        ZonedDateTime rev = vcard.getUpdatedAt() != null ? vcard.getUpdatedAt() : ZonedDateTime.now(ZoneOffset.UTC);
        sb.append("REV:").append(REV_FORMAT.format(rev.withZoneSameInstant(ZoneOffset.UTC))).append(CRLF);
        sb.append("END:VCARD").append(CRLF);
        return sb.toString();
    }

    public static String resolveDisplayName(TenantVcard vcard, TenantOrganization org) {
        String joined = joinNonBlank(" ", firstNonBlank(vcard.getFirstName()), firstNonBlank(vcard.getLastName()));
        return firstNonBlank(
            vcard.getDisplayName(),
            joined,
            org != null ? org.getContactPersonName() : null,
            vcard.getOrganizationName(),
            org != null ? org.getOrganizationName() : null,
            "Contact"
        );
    }

    public static String resolveFilename(TenantVcard vcard, TenantOrganization org) {
        String raw = firstNonBlank(vcard.getDownloadFilename(), resolveDisplayName(vcard, org), vcard.getSlug(), "contact");
        if (raw.toLowerCase().endsWith(".vcf")) {
            raw = raw.substring(0, raw.length() - 4);
        }
        String safe = raw.replaceAll("[^a-zA-Z0-9._-]+", "_").replaceAll("^_+|_+$", "");
        if (safe.isEmpty()) {
            safe = "contact";
        }
        return safe + ".vcf";
    }

    private static void appendSocial(StringBuilder sb, String type, String url) {
        String clean = firstNonBlank(url);
        if (clean != null) {
            sb.append("X-SOCIALPROFILE;TYPE=").append(type).append(':').append(sanitizeSingleLine(clean)).append(CRLF);
        }
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value
            .replace("\\", "\\\\")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n")
            .replace(";", "\\;")
            .replace(",", "\\,");
    }

    private static String sanitizeSingleLine(String value) {
        return value == null ? "" : value.replace("\r", "").replace("\n", "").trim();
    }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }

    private static String joinNonBlank(String delimiter, String... values) {
        List<String> parts = new ArrayList<>();
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                parts.add(v.trim());
            }
        }
        return parts.isEmpty() ? null : String.join(delimiter, parts);
    }
}
