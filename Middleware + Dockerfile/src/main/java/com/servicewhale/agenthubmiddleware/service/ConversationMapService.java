package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.model.ConversationIdMap;
import com.servicewhale.agenthubmiddleware.repo.ConversationIdMapRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class ConversationMapService {

    private static final Logger log = LoggerFactory.getLogger(ConversationMapService.class);

    private final ConversationIdMapRepository repo;

    @PersistenceContext
    private EntityManager entityManager;

    public ConversationMapService(ConversationIdMapRepository repo) {
        this.repo = repo;
    }

    @Cacheable(cacheNames = "conversationByAccAndConvo", key = "#cwAccId + '|' + #cwConvoId")
    public Optional<ConversationIdMap> findByCwAccIdAndCwConvoId(Long cwAccId, Long cwConvoId) {
        Optional<ConversationIdMap> result = repo.findByCwConvoIdAndCwAccId(cwConvoId, cwAccId);
        log.debug("[ConversationMap] findByAccAndConvo cwAccId={} cwConvoId={} resultPresent={}",
                cwAccId, cwConvoId, result.isPresent());
        return result;
    }

    @Transactional
    @CacheEvict(cacheNames = "conversationByAccAndConvo", key = "#cwAccId + '|' + #cwConvoId")
    public ConversationIdMap saveNew(Long cwAccId,
                                     Long cwConvoId,
                                     Long contractorSwId,
                                     String contractorEmail,
                                     String homeownerEmail,
                                     String homeownerPhone,
                                     String homeownerName,
                                     Long swLeadId,
                                     String channel,
                                     Instant createdAt) {
        // Try upsert: insert and ignore if already exists
        int affected = repo.insertIgnoreOnConflict(
                cwAccId,
                cwConvoId,
                contractorSwId,
                contractorEmail,
                homeownerEmail,
                homeownerPhone,
                homeownerName,
                swLeadId,
                channel,
                createdAt
        );
        if (affected == 1) {
            // Insert succeeded; read row back to return populated entity
            Optional<ConversationIdMap> inserted = repo.findByCwConvoIdAndCwAccId(cwConvoId, cwAccId);
            ConversationIdMap saved = inserted.orElseThrow(() -> new IllegalStateException("inserted conversation_id_map not found"));
            log.info("[ConversationMap] Saved new conversation row id={} cwAccId={} cwConvoId={} channel={}",
                    saved.getId(), cwAccId, cwConvoId, channel);
            return saved;
        }
        // Conflict (already existed); clear persistence context defensively and return existing
        try { entityManager.clear(); } catch (Exception ignored) {}
        return repo.findByCwConvoIdAndCwAccId(cwConvoId, cwAccId)
                .orElseThrow(() -> new IllegalStateException("conversation_id_map row already exists but cannot be read for cwAccId=" + cwAccId + " cwConvoId=" + cwConvoId));
    }

    @Transactional
    @CacheEvict(cacheNames = "conversationByAccAndConvo", key = "#cwAccId + '|' + #cwConvoId")
    public void updateUpdatedAt(Long cwAccId, Long cwConvoId, Instant updatedAt) {
        ConversationIdMap row = repo.findByCwConvoIdAndCwAccId(cwConvoId, cwAccId)
                .orElseThrow(() -> new IllegalStateException("conversation_id_map row not found for cwAccId=" + cwAccId + " cwConvoId=" + cwConvoId));
        row.setUpdatedAt(updatedAt);
        repo.saveAndFlush(row);
        log.debug("[ConversationMap] Updated updated_at for cwAccId={} cwConvoId={} to {}", cwAccId, cwConvoId, updatedAt);
    }
}
