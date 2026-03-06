package com.servicewhale.agenthubmiddleware.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
@ConfigurationProperties(prefix = "agent-hub")
public class AgentHubProperties {

    /**
     * Base URL for the Chatwoot/Agent Hub frontend host when making Chatwoot API calls.
     *
     * Sourced from env var AGENT_HUB_FRONTEND_URL via application.properties.
     */
    private String frontendUrl;

    /**
     * Chatwoot platform API key.
     * Sourced from env var PLATFORM_API_KEY via application.properties.
     */
    private String platformApiKey;

    /**
     * Chatwoot super-admin (account-level) API key.
     * Sourced from env var SUPER_ADMIN_API_KEY via application.properties.
     */
    private String superAdminApiKey;

    /**
     * Chatwoot super-admin user id.
     * Sourced from env var SUPER_ADMIN_USER_ID via application.properties.
     */
    private Integer superAdminUserId;

    /**
     * SW Core webhook URL (where this middleware forwards conversation/message events).
     *
     * Sourced from env var SW_CORE_WEBHOOK_URL via application.properties.
     */
    private String swCoreWebhookUrl;

    public String getFrontendUrl() {
        if (frontendUrl == null) {
            throw new IllegalStateException("agent-hub.frontend-url (AGENT_HUB_FRONTEND_URL) is required");
        }
        return frontendUrl;
    }

    public void setFrontendUrl(String frontendUrl) {
        this.frontendUrl = normalizeBaseUrl(frontendUrl);
    }

    public String getPlatformApiKey() {
        if (platformApiKey == null) {
            throw new IllegalStateException("agent-hub.platform-api-key (PLATFORM_API_KEY) is required");
        }
        return platformApiKey;
    }

    public void setPlatformApiKey(String platformApiKey) {
        this.platformApiKey = normalizeRequiredString(platformApiKey, "agent-hub.platform-api-key (PLATFORM_API_KEY)");
    }

    public String getSuperAdminApiKey() {
        if (superAdminApiKey == null) {
            throw new IllegalStateException("agent-hub.super-admin-api-key (SUPER_ADMIN_API_KEY) is required");
        }
        return superAdminApiKey;
    }

    public void setSuperAdminApiKey(String superAdminApiKey) {
        this.superAdminApiKey = normalizeRequiredString(superAdminApiKey, "agent-hub.super-admin-api-key (SUPER_ADMIN_API_KEY)");
    }

    public int getSuperAdminUserId() {
        if (superAdminUserId == null) {
            throw new IllegalStateException("agent-hub.super-admin-user-id (SUPER_ADMIN_USER_ID) is required");
        }
        return superAdminUserId;
    }

    public void setSuperAdminUserId(Integer superAdminUserId) {
        if (superAdminUserId == null || superAdminUserId <= 0) {
            throw new IllegalArgumentException("agent-hub.super-admin-user-id (SUPER_ADMIN_USER_ID) must be > 0");
        }
        this.superAdminUserId = superAdminUserId;
    }

    public String getSwCoreWebhookUrl() {
        if (swCoreWebhookUrl == null) {
            throw new IllegalStateException("agent-hub.sw-core-webhook-url (SW_CORE_WEBHOOK_URL) is required");
        }
        return swCoreWebhookUrl;
    }

    public void setSwCoreWebhookUrl(String swCoreWebhookUrl) {
        this.swCoreWebhookUrl = normalizeHttpUrl(swCoreWebhookUrl, "agent-hub.sw-core-webhook-url (SW_CORE_WEBHOOK_URL)");
    }

    /**
     * Ensures:
     * - non-null/non-blank
     * - http/https scheme
     * - no trailing slash ("https://x/" -> "https://x")
     */
    static String normalizeBaseUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("agent-hub.frontend-url (AGENT_HUB_FRONTEND_URL) must not be blank");
        }
        String trimmed = raw.trim();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid agent-hub.frontend-url (AGENT_HUB_FRONTEND_URL): " + raw, e);
        }

        String scheme = uri.getScheme();
        if (scheme == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("agent-hub.frontend-url must start with http:// or https:// (got: " + raw + ")");
        }

        // strip trailing slashes
        String normalized = trimmed;
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static String normalizeRequiredString(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank");
        }
        return raw.trim();
    }

    private static String normalizeHttpUrl(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank");
        }
        String trimmed = raw.trim();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid " + label + ": " + raw, e);
        }
        String scheme = uri.getScheme();
        if (scheme == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException(label + " must start with http:// or https:// (got: " + raw + ")");
        }
        return trimmed;
    }
}
