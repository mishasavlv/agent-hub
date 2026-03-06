package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.model.ContractorIdMap;
import com.servicewhale.agenthubmiddleware.repo.ContractorIdMapRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdMapService {

    private final ContractorIdMapRepository repo;
    private final ChatwootClient chatwootClient;
    private static final Logger log = LoggerFactory.getLogger(IdMapService.class);

    public IdMapService(ContractorIdMapRepository repo, ChatwootClient chatwootClient) {
        this.repo = repo;
        this.chatwootClient = chatwootClient;
    }

    @Cacheable(cacheNames = "idmapByCw", key = "#cwAccId")
    public Optional<Long> swIdForCw(Long cwAccId) {
        Optional<Long> result =
                repo.findByCwAccId(cwAccId).map(ContractorIdMap::getContractorSwId);
        log.debug("[IdMap] swIdForCw cwAccId={} result={}", cwAccId, result);
        return result;
    }

    @Cacheable(cacheNames = "idmapBySw", key = "#cSwId")
    public Optional<Long> cwIdForSw(Long cSwId) {
        Optional<Long> result =
                repo.findByContractorSwId(cSwId).map(ContractorIdMap::getCwAccId);
        log.debug("[IdMap] cwIdForSw cSwId={} result={}", cSwId, result);
        return result;
    }

    @Cacheable(cacheNames = "idmapRowBySw", key = "#cSwId")
    public Optional<ContractorIdMap> findByContractorSwId(Long cSwId) {
        return repo.findByContractorSwId(cSwId);
    }

    @Cacheable(cacheNames = "idmapRowByCw", key = "#cwAccId")
    public Optional<ContractorIdMap> findByCwAccId(Long cwAccId) {
        return repo.findByCwAccId(cwAccId);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "idmapByCw", key = "#cwAccId"),
            @CacheEvict(cacheNames = "idmapBySw", key = "#cSwId"),
            @CacheEvict(cacheNames = "idmapRowByCw", key = "#cwAccId"),
            @CacheEvict(cacheNames = "idmapRowBySw", key = "#cSwId")
    })
    public ContractorIdMap upsertBasic(Long cwAccId, Long cSwId) {
        // VERY basic: just ids + placeholder name/email so DB not-null is satisfied
        log.info("[IdMap] upsertBasic cwAccId={} cSwId={}", cwAccId, cSwId);

        Optional<ContractorIdMap> existingByCw = repo.findByCwAccId(cwAccId);
        Optional<ContractorIdMap> existingBySw = repo.findByContractorSwId(cSwId);

        ContractorIdMap row;
        if (existingByCw.isPresent() && existingBySw.isPresent()) {
            boolean same = existingByCw.get().getId().equals(existingBySw.get().getId());
            if (!same) {
                throw new IllegalStateException("cwAccId and cSwId already mapped to different rows");
            }
            row = existingByCw.get();
        } else if (existingByCw.isPresent()) {
            row = existingByCw.get();
            row.setContractorSwId(cSwId);
        } else if (existingBySw.isPresent()) {
            row = existingBySw.get();
            row.setCwAccId(cwAccId);
        } else {
            row = new ContractorIdMap(cwAccId, cSwId);
        }

        if (row.getContractorEmail() == null) {
            row.setContractorEmail("unknown@example.com");
        }
        if (row.getBusinessName() == null) {
            row.setBusinessName("UNKNOWN");
        }
        if (row.getCwUserId() == null) {
            row.setCwUserId(-1L);
        }

        row.setUpdatedAt(Instant.now());
        return repo.saveAndFlush(row);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "idmapByCw", key = "#cwAccId"),
            @CacheEvict(cacheNames = "idmapBySw", key = "#cSwId"),
            @CacheEvict(cacheNames = "idmapRowByCw", key = "#cwAccId"),
            @CacheEvict(cacheNames = "idmapRowBySw", key = "#cSwId")
    })
    public ContractorIdMap upsertFull(Long cwAccId,
                                      Long cSwId,
                                      String contractorEmail,
                                      String businessName,
                                      Long cwUserId,
                                      String[] activeChannels,
                                      String[] deactivatedChannels,
                                      boolean aiEnabled,
                                      boolean advancedAiEnabled) {

        log.info("[IdMap] UPSERT FULL cwAccId={} cSwId={} email={} businessName={} cwUserId={}",
                cwAccId, cSwId, contractorEmail, businessName, cwUserId);

        Optional<ContractorIdMap> byCw = repo.findByCwAccId(cwAccId);
        Optional<ContractorIdMap> bySw = repo.findByContractorSwId(cSwId);

        ContractorIdMap row;

        if (byCw.isPresent() && bySw.isPresent()) {
            boolean same = byCw.get().getId().equals(bySw.get().getId());
            if (!same) {
                log.error("[IdMap] Conflict: cwAccId and cSwId mapped to different rows cwAccId={} cSwId={}",
                        cwAccId, cSwId);
                throw new IllegalStateException("cwAccId and cSwId already mapped to different rows");
            }
            row = byCw.get();
            log.info("[IdMap] Updating existing mapping id={} (both cw & sw present)", row.getId());
        } else if (byCw.isPresent()) {
            row = byCw.get();
            log.info("[IdMap] Updating cw row id={} set cSwId={} (old={})",
                    row.getId(), cSwId, row.getContractorSwId());
            row.setContractorSwId(cSwId);
        } else if (bySw.isPresent()) {
            row = bySw.get();
            log.info("[IdMap] Updating sw row id={} set cwAccId={} (old={})",
                    row.getId(), cwAccId, row.getCwAccId());
            row.setCwAccId(cwAccId);
        } else {
            row = new ContractorIdMap(cwAccId, cSwId);
            log.info("[IdMap] Creating new mapping cwAccId={} cSwId={}", cwAccId, cSwId);
        }

        row.setContractorEmail(contractorEmail);
        row.setBusinessName(businessName);
        row.setCwUserId(cwUserId);
        row.setActiveChannels(activeChannels);
        row.setDeactivatedChannels(deactivatedChannels);
        row.setAiEnabled(aiEnabled);
        row.setAdvancedAiEnabled(advancedAiEnabled);
        row.setUpdatedAt(Instant.now());

        ContractorIdMap saved = repo.saveAndFlush(row);
        log.info("[IdMap] Saved mapping id={} cwAccId={} cSwId={}", saved.getId(), saved.getCwAccId(), saved.getContractorSwId());
        return saved;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "idmapBySw", key = "#cSwId"),
            @CacheEvict(cacheNames = "idmapRowBySw", key = "#cSwId")
    })
    public Optional<ContractorIdMap> updateChannelsAndAi(Long cSwId,
                                                         String[] activeChannels,
                                                         String[] deactivatedChannels,
                                                         Boolean aiEnabled,
                                                         Boolean advancedAiEnabled) {
        return repo.findByContractorSwId(cSwId).map(row -> {
            log.info("[IdMap] updateChannelsAndAi cSwId={} activeChannels={} deactivatedChannels={} aiEnabled={} advancedAiEnabled={}",
                    cSwId, activeChannels, deactivatedChannels, aiEnabled, advancedAiEnabled);

            if (activeChannels != null) {
                row.setActiveChannels(activeChannels);
            }
            if (deactivatedChannels != null) {
                row.setDeactivatedChannels(deactivatedChannels);
            }
            if (aiEnabled != null) {
                row.setAiEnabled(aiEnabled);
            }
            if (advancedAiEnabled != null) {
                row.setAdvancedAiEnabled(advancedAiEnabled);
            }

            row.setUpdatedAt(Instant.now());
            return repo.saveAndFlush(row);
        });
    }

    public Map<String, String> fetchWebsiteTokensForChannels(ContractorIdMap row, List<String> channels) {
        Long accountId = row.getCwAccId();
        Long cSwId = row.getContractorSwId();
        Map<String, String> result = new LinkedHashMap<>();

        List<Map<String, Object>> inboxes = chatwootClient.listInboxes(accountId);
        Map<String, Map<String, Object>> inboxByName = new HashMap<>();
        for (Map<String, Object> inbox : inboxes) {
            Object nameObj = inbox.get("name");
            if (nameObj instanceof String name) {
                inboxByName.put(name, inbox);
            }
        }

        for (String ch : channels) {
            String inboxName = OnboardingService.CHANNEL_INBOX_NAMES.getOrDefault(ch, ch);
            Map<String, Object> inbox = inboxByName.get(inboxName);
            String key = cSwId + "_" + ch;
            if (inbox == null) {
                result.put(key, "ERROR 404");
            } else {
                Object tokenObj = inbox.get("website_token");
                if (tokenObj instanceof String token && !token.isBlank()) {
                    result.put(key, token);
                } else {
                    result.put(key, "ERROR 404");
                }
            }
        }

        return result;
    }

    public Map<String, String> fetchAllWebsiteTokens(ContractorIdMap row) {
        Long accountId = row.getCwAccId();
        Long cSwId = row.getContractorSwId();
        Map<String, String> result = new LinkedHashMap<>();

        List<Map<String, Object>> inboxes = chatwootClient.listInboxes(accountId);
        for (Map<String, Object> inbox : inboxes) {
            Object nameObj = inbox.get("name");
            Object tokenObj = inbox.get("website_token");
            if (nameObj instanceof String inboxName && tokenObj instanceof String token && !token.isBlank()) {
                String channelCode = OnboardingService.CHANNEL_INBOX_NAMES.entrySet().stream()
                        .filter(e -> e.getValue().equals(inboxName))
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse("SOLO_BUTTON");
                String key = cSwId + "_" + channelCode;
                result.put(key, token);
            }
        }

        return result;
    }
}
