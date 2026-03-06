package com.servicewhale.agenthubmiddleware.model;

import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(
        name = "contractor_id_map",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"c_sw_id"}),
                @UniqueConstraint(columnNames = {"cw_acc_id"})
        }
)
@EntityListeners(AuditingEntityListener.class)
public class ContractorIdMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "c_email", nullable = false, length = 255)
    private String contractorEmail;

    @Column(name = "business_name", nullable = false, length = 255)
    private String businessName;

    @Column(name = "c_sw_id", nullable = false, unique = true)
    private Long contractorSwId;

    @Column(name = "cw_acc_id", nullable = false, unique = true)
    private Long cwAccId;

    @Column(name = "cw_user_id", nullable = false)
    private Long cwUserId;

    @Column(name = "active_channels")
    private String[] activeChannels;

    @Column(name = "deactivated_channels")
    private String[] deactivatedChannels;

    @Column(name = "ai_enabled", nullable = false)
    private boolean aiEnabled = false;

    @Column(name = "advanced_ai_enabled", nullable = false)
    private boolean advancedAiEnabled = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ContractorIdMap() {
    }

    public ContractorIdMap(Long cwAccId, Long contractorSwId) {
        this.cwAccId = cwAccId;
        this.contractorSwId = contractorSwId;
    }

    public Long getId() {
        return id;
    }

    public String getContractorEmail() {
        return contractorEmail;
    }

    public void setContractorEmail(String contractorEmail) {
        this.contractorEmail = contractorEmail;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Long getContractorSwId() {
        return contractorSwId;
    }

    public void setContractorSwId(Long contractorSwId) {
        this.contractorSwId = contractorSwId;
    }

    public Long getCwAccId() {
        return cwAccId;
    }

    public void setCwAccId(Long cwAccId) {
        this.cwAccId = cwAccId;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
