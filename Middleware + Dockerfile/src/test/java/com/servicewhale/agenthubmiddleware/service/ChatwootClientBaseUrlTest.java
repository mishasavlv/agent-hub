package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.config.AgentHubProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatwootClientBaseUrlTest {

    @Test
    void clientUsesConfiguredBaseUrlInEndpoints() {
        AgentHubProperties props = new AgentHubProperties();
        props.setFrontendUrl("http://24.144.124.114:3000/");

        ChatwootClientImpl client = new ChatwootClientImpl(new RestTemplate(), props);

        // We can’t call external network here. Instead, verify the URL builder behavior.
        String url = client.buildUrl("/platform/api/v1/accounts");
        assertTrue(url.startsWith("http://24.144.124.114:3000/platform/api/v1/accounts"));
    }
}
