package com.servicewhale.agenthubmiddleware.web;

import com.servicewhale.agenthubmiddleware.service.OnboardingService;
import com.servicewhale.agenthubmiddleware.service.ChatwootClientException;
import com.servicewhale.agenthubmiddleware.web.dto.OnboardingRequest;
import com.servicewhale.agenthubmiddleware.web.dto.OnboardingResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/onboarding")
public class OnboardingController {

    private final OnboardingService onboardingService;
    private static final Logger log = LoggerFactory.getLogger(OnboardingController.class);

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping
    public ResponseEntity<?> onboard(@RequestBody OnboardingRequest request) {
        log.info("[OnboardingController] POST /onboarding received contractorSwId={} channels={} name={} email={} website={} aiEnabled={} advancedAiEnabled={}",
                request.getContractorSwId(), request.getChannels(), request.getName(), request.getEmail(), request.getContractorWebsite(),
                request.isAiEnabled(), request.isAdvancedAiEnabled());
        try {
            OnboardingResponse response = onboardingService.onboard(request);
            log.info("[OnboardingController] POST /onboarding completed contractorSwId={} channels={} deactivatedChannels={} aiEnabled={} advancedAiEnabled={} newTokens={} deactivateTokens={}",
                    response.getContractorSwId(), response.getChannels(), response.getDeactivatedChannels(),
                    response.isAiEnabled(), response.isAdvancedAiEnabled(),
                    response.getNewChannelsWebsiteTokens(), response.getChannelsToDeactivate());
            return ResponseEntity.ok(response);
        } catch (ChatwootClientException ex) {
            log.error("[OnboardingController] Chatwoot error during onboarding contractorSwId={} url={} status={} message={} responseBody={}",
                    request.getContractorSwId(), ex.getUrl(), ex.getStatus(), ex.getMessage(), ex.getResponseBody());
            Map<String, Object> body = new HashMap<>();
            body.put("errorType", "chatwoot");
            body.put("errorMessage", ex.getMessage());
            body.put("chatwootUrl", ex.getUrl());
            body.put("chatwootStatus", ex.getStatus() != null ? ex.getStatus().value() : null);
            body.put("chatwootStatusText", ex.getStatus() != null ? ex.getStatus().toString() : null);
            body.put("chatwootResponseBody", ex.getResponseBody());
            body.put("chatwootRequestBody", ex.getRequestBody());
            body.put("contractorSwId", request.getContractorSwId());
            body.put("channels", request.getChannels());
            return ResponseEntity.badRequest().body(body);
        }
    }
}
