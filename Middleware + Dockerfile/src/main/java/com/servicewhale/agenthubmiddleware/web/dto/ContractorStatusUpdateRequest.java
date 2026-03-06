package com.servicewhale.agenthubmiddleware.web.dto;

public class ContractorStatusUpdateRequest {

    private String[] activeChannels;
    private String[] deactivatedChannels;
    private Boolean aiEnabled;
    private Boolean advancedAiEnabled;

    public String[] getActiveChannels() {
        return activeChannels;
    }

    public void setActiveChannels(String[] activeChannels) {
        this.activeChannels = activeChannels;
    }

    public String[] getDeactivatedChannels() {
        return deactivatedChannels;
    }

    public void setDeactivatedChannels(String[] deactivatedChannels) {
        this.deactivatedChannels = deactivatedChannels;
    }

    public Boolean getAiEnabled() {
        return aiEnabled;
    }

    public void setAiEnabled(Boolean aiEnabled) {
        this.aiEnabled = aiEnabled;
    }

    public Boolean getAdvancedAiEnabled() {
        return advancedAiEnabled;
    }

    public void setAdvancedAiEnabled(Boolean advancedAiEnabled) {
        this.advancedAiEnabled = advancedAiEnabled;
    }
}
