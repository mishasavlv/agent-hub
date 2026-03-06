package com.servicewhale.agenthubmiddleware.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OnboardingRequest {

    @JsonProperty("c_name")
    private String name;

    @JsonProperty("c_email")
    private String email;

    @JsonProperty("c_sw_id")
    private Long contractorSwId;

    @JsonProperty("c_website")
    private String contractorWebsite;

    // Desired state for channels, e.g. ["IKO", "BW", "GEA", "SOLO_BUTTON"]
    @JsonProperty("channels")
    private List<String> channels;

    @JsonProperty("ai_enabled")
    private boolean aiEnabled;

    @JsonProperty("advanced_ai_enabled")
    private boolean advancedAiEnabled;

    // Only necessary if onboarding for SOLO_BUTTON / website widget
    @JsonProperty("website_color")
    private String websiteColor;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getContractorSwId() { return contractorSwId; }
    public void setContractorSwId(Long contractorSwId) { this.contractorSwId = contractorSwId; }

    public String getContractorWebsite() { return contractorWebsite; }
    public void setContractorWebsite(String contractorWebsite) { this.contractorWebsite = contractorWebsite; }

    public List<String> getChannels() { return channels; }
    public void setChannels(List<String> channels) { this.channels = channels; }

    public boolean isAiEnabled() { return aiEnabled; }
    public void setAiEnabled(boolean aiEnabled) { this.aiEnabled = aiEnabled; }

    public boolean isAdvancedAiEnabled() { return advancedAiEnabled; }
    public void setAdvancedAiEnabled(boolean advancedAiEnabled) { this.advancedAiEnabled = advancedAiEnabled; }

    public String getWebsiteColor() { return websiteColor; }
    public void setWebsiteColor(String websiteColor) { this.websiteColor = websiteColor; }
}
