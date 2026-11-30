package com.adwiiseagent.service.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Thin client for the Calendly v2 API, called with the site owner's own personal access token.
 * See https://developer.calendly.com/api-docs.
 */
@Component
public class CalendlyApiClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper objectMapper;
    private final String apiBaseUrl;

    public CalendlyApiClient(
        ObjectMapper objectMapper,
        @Value("${profile-booking.calendly-api-base-url:https://api.calendly.com}") String apiBaseUrl
    ) {
        this.objectMapper = objectMapper;
        this.apiBaseUrl = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
    }

    /** A Calendly call that did not return 2xx. {@code status} 401 means the token was refused. */
    public static class CalendlyApiException extends RuntimeException {

        private final int status;

        public CalendlyApiException(int status, String message) {
            super(message);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }

    /** {@code GET /users/me}: the token's user (uri, email, name, timezone, scheduling_url, current_organization). */
    public JsonNode currentUser(String token) {
        return send(token, "GET", apiBaseUrl + "/users/me", null).path("resource");
    }

    /** {@code GET <event type uri>}: name and scheduling_url of an event type. */
    public JsonNode getResource(String token, String resourceUri) {
        return send(token, "GET", resourceUri, null).path("resource");
    }

    /**
     * {@code POST /webhook_subscriptions} for invitee.created and invitee.canceled on this user.
     * Returns the new subscription's uri.
     */
    public String createWebhookSubscription(String token, String callbackUrl, String organizationUri, String userUri, String signingKey) {
        Map<String, Object> body = Map.of(
            "url",
            callbackUrl,
            "events",
            List.of("invitee.created", "invitee.canceled"),
            "organization",
            organizationUri,
            "user",
            userUri,
            "scope",
            "user",
            "signing_key",
            signingKey
        );
        return send(token, "POST", apiBaseUrl + "/webhook_subscriptions", body).path("resource").path("uri").asText(null);
    }

    /** {@code DELETE <webhook subscription uri>}. A subscription that is already gone (404) counts as deleted. */
    public void deleteWebhookSubscription(String token, String subscriptionUri) {
        try {
            send(token, "DELETE", subscriptionUri, null);
        } catch (CalendlyApiException ex) {
            if (ex.getStatus() != 404) {
                throw ex;
            }
        }
    }

    /** {@code GET /scheduled_events} for one user between two ISO times, active and canceled, all pages. */
    public List<JsonNode> listScheduledEvents(String token, String userUri, String minStartTime, String maxStartTime) {
        String url =
            apiBaseUrl +
            "/scheduled_events?count=100&user=" +
            encode(userUri) +
            "&min_start_time=" +
            encode(minStartTime) +
            "&max_start_time=" +
            encode(maxStartTime);
        return collectPages(token, url);
    }

    /** {@code GET <event uri>/invitees}, all pages. */
    public List<JsonNode> listInvitees(String token, String eventUri) {
        return collectPages(token, eventUri + "/invitees?count=100");
    }

    private List<JsonNode> collectPages(String token, String firstUrl) {
        List<JsonNode> items = new ArrayList<>();
        String url = firstUrl;
        int pages = 0;
        while (url != null && pages < 50) {
            JsonNode page = send(token, "GET", url, null);
            page.path("collection").forEach(items::add);
            String next = page.path("pagination").path("next_page").asText(null);
            url = next == null || next.isBlank() || "null".equals(next) ? null : next;
            pages++;
        }
        return items;
    }

    private JsonNode send(String token, String method, String url, Object body) {
        if (!url.startsWith(apiBaseUrl + "/")) {
            // Resource uris come from Calendly; never send the owner's token anywhere else.
            throw new CalendlyApiException(400, "Not a Calendly API url: " + url);
        }
        try {
            HttpRequest.Builder request = HttpRequest
                .newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json");
            if (body != null) {
                request.header("Content-Type", "application/json");
                request.method(method, HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)));
            } else {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                throw new CalendlyApiException(
                    status,
                    "Calendly " + method + " " + url + " returned " + status + ": " + abbreviate(response.body())
                );
            }
            String text = response.body();
            return text == null || text.isBlank() ? objectMapper.createObjectNode() : objectMapper.readTree(text);
        } catch (IOException ex) {
            throw new CalendlyApiException(0, "Calendly " + method + " " + url + " failed: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new CalendlyApiException(0, "Calendly call interrupted");
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}
