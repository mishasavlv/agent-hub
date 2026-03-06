package com.servicewhale.agenthubmiddleware.web.dto;

public class ContractorFullUpsertRequest {

    private Long cSwId;
    private Long cwAccId;
    private String cEmail;
    private String businessName;
    private Long cwUserId;
    private String[] activeChannels;
    private String[] deactivatedChannels;
    private boolean aiEnabled;
    private boolean advancedAiEnabled;

    public Long getCSwId() {
        return cSwId;
    }

    public void setCSwId(Long cSwId) {
        this.cSwId = cSwId;
    }

    public Long getCwAccId() {
        return cwAccId;
    }

    public void setCwAccId(Long cwAccId) {
        this.cwAccId = cwAccId;
    }

    public String getCEmail() {
        return cEmail;
    }

    public void setCEmail(String cEmail) {
        this.cEmail = cEmail;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Long getCwUserId() {
        return cwUserId;
    }

    public void setCwUserId(Long cwUserId) {
        this.cwUserId = cwUserId;
    }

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

    public boolean isAiEnabled() {
        return aiEnabled;
    }

    public void setAiEnabled(boolean aiEnabled) {
        this.aiEnabled = aiEnabled;
    }

    public boolean isAdvancedAiEnabled() {
        return advancedAiEnabled;
    }

    public void setAdvancedAiEnabled(boolean advancedAiEnabled) {
        this.advancedAiEnabled = advancedAiEnabled;
    }
}
