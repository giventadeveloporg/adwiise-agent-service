package com.adwiiseagent.service.validation;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Builds readable event share-link slugs, e.g. "New Year's Eve 2026" -> "new-years-eve-2026".
 * Keep in sync with the SQL backfill (adwiise-agent-database-repo SQLS/migrations/20261210210000_event_details_slug.sql)
 * and the TypeScript helper in the admin app (src/lib/eventSlug.ts).
 */
public final class EventSlugs {

    public static final int MAX_LENGTH = 80;

    private EventSlugs() {}

    /** Returns the normalized slug, or null when nothing usable remains. */
    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        String s = Normalizer.normalize(input, Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
        s = s.replaceAll("['\u2019`]", "").toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        if (s.length() > MAX_LENGTH) {
            s = s.substring(0, MAX_LENGTH).replaceAll("-+$", "");
        }
        if (s.isEmpty()) {
            return null;
        }
        // A purely numeric slug would be read as an event id by the public sites.
        if (s.matches("\\d+")) {
            s = "event-" + s;
        }
        return s;
    }

    public static String withSuffix(String base, int n) {
        String suffix = "-" + n;
        String head = base.length() + suffix.length() > MAX_LENGTH ? base.substring(0, MAX_LENGTH - suffix.length()) : base;
        return head.replaceAll("-+$", "") + suffix;
    }
}
