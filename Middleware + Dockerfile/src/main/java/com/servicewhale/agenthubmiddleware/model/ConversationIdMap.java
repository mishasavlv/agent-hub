package com.servicewhale.agenthubmiddleware.model;

import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(
        name = "conversation_id_map",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"cw_convo_id", "cw_acc_id"})
        }
)
@EntityListeners(AuditingEntityListener.class)
public class ConversationIdMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // Chatwoot conversation id
    @Column(name = "cw_convo_id", nullable = false)
    private Long cwConvoId;

    // ServiceWhale contractor id
    @Column(name = "c_sw_id", nullable = false)
    private Long contractorSwId;

    // Chatwoot account id
    @Column(name = "cw_acc_id", nullable = false)
    private Long cwAccId;

    // contractor email (from contractor_id_map)
    @Column(name = "c_email", nullable = false, length = 255)
    private String contractorEmail;

    // homeowner email
    @Column(name = "h_email", nullable = false, length = 255)
    private String homeownerEmail;

    // homeowner phone
    @Column(name = "h_phone", length = 30)
    private String homeownerPhone;

    // homeowner name
    @Column(name = "h_name", nullable = false, length = 255)
    private String homeownerName;

    // SW Core lead id
    @Column(name = "sw_lead_id", nullable = false)
    private Long swLeadId;

    // Channel code (e.g., IKO, ES, SOLO_BUTTON)
    @Column(name = "channel", nullable = false, length = 30)
    private String channel;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // ---- constructors ----

    public ConversationIdMap() {
    }

    public ConversationIdMap(Long cwConvoId,
                             Long contractorSwId,
                             Long cwAccId,
                             String contractorEmail,
                             String homeownerEmail,
                             String homeownerPhone,
                             String homeownerName,
                             Long swLeadId,
                             String channel,
                             Instant createdAt) {
        this.cwConvoId = cwConvoId;
        this.contractorSwId = contractorSwId;
        this.cwAccId = cwAccId;
        this.contractorEmail = contractorEmail;
        this.homeownerEmail = homeownerEmail;
        this.homeownerPhone = homeownerPhone;
        this.homeownerName = homeownerName;
        this.swLeadId = swLeadId;
        this.channel = channel;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    // ---- getters & setters ----

    public Long getId() {
        return id;
    }

    public Long getCwConvoId() {
        return cwConvoId;
    }

    public void setCwConvoId(Long cwConvoId) {
        this.cwConvoId = cwConvoId;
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

    public String getContractorEmail() {
        return contractorEmail;
    }

    public void setContractorEmail(String contractorEmail) {
        this.contractorEmail = contractorEmail;
    }

    public String getHomeownerEmail() {
        return homeownerEmail;
    }

    public void setHomeownerEmail(String homeownerEmail) {
        this.homeownerEmail = homeownerEmail;
    }

    public String getHomeownerPhone() {
        return homeownerPhone;
    }

    public void setHomeownerPhone(String homeownerPhone) {
        this.homeownerPhone = homeownerPhone;
    }

    public String getHomeownerName() {
        return homeownerName;
    }

    public void setHomeownerName(String homeownerName) {
        this.homeownerName = homeownerName;
    }

    public Long getSwLeadId() {
        return swLeadId;
    }

    public void setSwLeadId(Long swLeadId) {
        this.swLeadId = swLeadId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
