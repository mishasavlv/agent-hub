package com.servicewhale.agenthubmiddleware.repo;

import com.servicewhale.agenthubmiddleware.model.ConversationIdMap;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ConversationIdMapRepository extends JpaRepository<ConversationIdMap, Long> {

    Optional<ConversationIdMap> findByCwConvoIdAndCwAccId(Long cwConvoId, Long cwAccId);

    boolean existsByCwConvoIdAndCwAccId(Long cwConvoId, Long cwAccId);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO agenthub.conversation_id_map (cw_convo_id, c_sw_id, cw_acc_id, c_email, h_email, h_phone, h_name, sw_lead_id, channel, created_at, updated_at) " +
            "VALUES (:cwConvoId, :contractorSwId, :cwAccId, :contractorEmail, :homeownerEmail, :homeownerPhone, :homeownerName, :swLeadId, :channel, :createdAt, :createdAt) " +
            "ON CONFLICT (cw_acc_id, cw_convo_id) DO NOTHING",
            nativeQuery = true)
    int insertIgnoreOnConflict(@Param("cwAccId") Long cwAccId,
                               @Param("cwConvoId") Long cwConvoId,
                               @Param("contractorSwId") Long contractorSwId,
                               @Param("contractorEmail") String contractorEmail,
                               @Param("homeownerEmail") String homeownerEmail,
                               @Param("homeownerPhone") String homeownerPhone,
                               @Param("homeownerName") String homeownerName,
                               @Param("swLeadId") Long swLeadId,
                               @Param("channel") String channel,
                               @Param("createdAt") Instant createdAt);
}
