package com.servicewhale.agenthubmiddleware.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OnboardingResponse {

    @JsonProperty("c_name")
    private String name;

    @JsonProperty("c_email")
    private String email;

    @JsonProperty("c_sw_id")
    private Long contractorSwId;

    @JsonProperty("c_website")
    private String contractorWebsite;

    // Final active channels state
    @JsonProperty("channels")
    private List<String> channels;

    // Final deactivated channels state
    @JsonProperty("deactivated_channels")
    private List<String> deactivatedChannels;

    @JsonProperty("ai_enabled")
    private boolean aiEnabled;

    @JsonProperty("advanced_ai_enabled")
    private boolean advancedAiEnabled;

    // map: key = <c_sw_id>_<channel_id>, value = website_token
    @JsonProperty("new_channels_website_tokens")
    private Map<String, String> newChannelsWebsiteTokens;

    // map: key = <c_sw_id>_<channel_id>, value = website_token
    @JsonProperty("channels_to_deactivate")
    private Map<String, String> channelsToDeactivate;

    // Optional: generated password for first-time onboarding
    @JsonProperty("generated_password")
    private String generatedPassword;

    public OnboardingResponse(String name,
                              String email,
                              Long contractorSwId,
                              String contractorWebsite,
                              List<String> channels,
                              List<String> deactivatedChannels,
                              boolean aiEnabled,
                              boolean advancedAiEnabled,
                              Map<String, String> newChannelsWebsiteTokens,
                              Map<String, String> channelsToDeactivate,
                              String generatedPassword) {
        this.name = name;
        this.email = email;
        this.contractorSwId = contractorSwId;
        this.contractorWebsite = contractorWebsite;
        this.channels = channels;
        this.deactivatedChannels = deactivatedChannels;
        this.aiEnabled = aiEnabled;
        this.advancedAiEnabled = advancedAiEnabled;
        this.newChannelsWebsiteTokens = newChannelsWebsiteTokens;
        this.channelsToDeactivate = channelsToDeactivate;
        this.generatedPassword = generatedPassword;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public Long getContractorSwId() { return contractorSwId; }
    public String getContractorWebsite() { return contractorWebsite; }
    public List<String> getChannels() { return channels; }
    public List<String> getDeactivatedChannels() { return deactivatedChannels; }
    public boolean isAiEnabled() { return aiEnabled; }
    public boolean isAdvancedAiEnabled() { return advancedAiEnabled; }
    public Map<String, String> getNewChannelsWebsiteTokens() { return newChannelsWebsiteTokens; }
    public Map<String, String> getChannelsToDeactivate() { return channelsToDeactivate; }
    public String getGeneratedPassword() { return generatedPassword; }
}
