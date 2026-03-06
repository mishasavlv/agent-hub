package com.servicewhale.agenthubmiddleware.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TestSwCoreWebhookController {

    private static final Logger log = LoggerFactory.getLogger(TestSwCoreWebhookController.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @PostMapping("/testswcorewebhook")
    public ResponseEntity<Map<String, Object>> handleTestWebhook(@RequestBody Map<String, Object> payload) {
        log.info("[TestSwCoreWebhook] payload={}", payload);

        try {
            String rawJson = OBJECT_MAPPER.writeValueAsString(payload);
            log.info("[TestSwCoreWebhook][RAW_JSON] {}", rawJson);
        } catch (JsonProcessingException e) {
            log.warn("[TestSwCoreWebhook] Failed to serialize payload to JSON for raw logging: {}", e.getMessage(), e);
        }

        String event = (String) payload.get("event");

        Map<String, Object> response = new HashMap<>();
        if ("conversation_created".equals(event)) {
            long leadId = generateRandomLeadId();
            response.put("lead_id", leadId);
        } else if ("message_created".equals(event)) {
            // Always succeed for message_created
            response.put("status", "success");
        } else {
            response.put("status", "ignored");
        }

        log.info("[TestSwCoreWebhook] response={}", response);

        String wrapped = "\n\n\n\n\n\n\n\n\n\n" +
                "[TestSwCoreWebhook][WRAP] request=" + payload + "\n\n" +
                "[TestSwCoreWebhook][WRAP] response=" + response +
                "\n\n\n\n\n\n\n\n\n\n";
        log.info(wrapped);

        return ResponseEntity.ok(response);
    }

    private long generateRandomLeadId() {
        long bound = 82_000_000_000L;
        long value = (Math.abs(RANDOM.nextLong()) % bound);
        if (value == 0) value = 1;
        return value;
    }
}
