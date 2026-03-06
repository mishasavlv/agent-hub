package com.servicewhale.agenthubmiddleware.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgentHubPropertiesTest {

    @Test
    void normalizeBaseUrl_stripsTrailingSlash() {
        assertEquals("https://example.com", AgentHubProperties.normalizeBaseUrl("https://example.com/"));
    }

    @Test
    void normalizeBaseUrl_rejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> AgentHubProperties.normalizeBaseUrl("  "));
    }

    @Test
    void normalizeBaseUrl_rejectsMissingScheme() {
        assertThrows(IllegalArgumentException.class, () -> AgentHubProperties.normalizeBaseUrl("example.com"));
    }

    @Test
    void apiKeyNormalization_trims() {
        AgentHubProperties props = new AgentHubProperties();
        props.setPlatformApiKey("  abc123  ");
        props.setSuperAdminApiKey("  def456  ");

        assertEquals("abc123", props.getPlatformApiKey());
        assertEquals("def456", props.getSuperAdminApiKey());
    }

    @Test
    void superAdminUserId_rejectsNonPositive() {
        AgentHubProperties props = new AgentHubProperties();
        assertThrows(IllegalArgumentException.class, () -> props.setSuperAdminUserId(0));
        assertThrows(IllegalArgumentException.class, () -> props.setSuperAdminUserId(-1));
    }

    @Test
    void swCoreWebhookUrl_rejectsMissingScheme() {
        AgentHubProperties props = new AgentHubProperties();
        assertThrows(IllegalArgumentException.class, () -> props.setSwCoreWebhookUrl("example.com:8080/test"));
    }

    @Test
    void swCoreWebhookUrl_acceptsHttp() {
        AgentHubProperties props = new AgentHubProperties();
        props.setSwCoreWebhookUrl("http://example.com/hook");
        assertEquals("http://example.com/hook", props.getSwCoreWebhookUrl());
    }
}
