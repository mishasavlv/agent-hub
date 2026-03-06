package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.config.AgentHubProperties;
import com.servicewhale.agenthubmiddleware.model.ConversationIdMap;
import com.servicewhale.agenthubmiddleware.model.ContractorIdMap;
import com.servicewhale.agenthubmiddleware.repo.ContractorIdMapRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationWebhookServiceImpl implements ConversationWebhookService {

    private static final Logger log = LoggerFactory.getLogger(ConversationWebhookServiceImpl.class);

    private final RestTemplate restTemplate;
    private final ContractorIdMapRepository contractorIdMapRepository;
    private final ConversationMapService conversationMapService;
    private final AgentHubProperties properties;

    private static final Map<String, String> INBOX_NAME_TO_CHANNEL_CODE;
    static {
        Map<String, String> m = new HashMap<>();
        for (Map.Entry<String, String> e : OnboardingService.CHANNEL_INBOX_NAMES.entrySet()) {
            m.put(e.getValue(), e.getKey());
        }
        INBOX_NAME_TO_CHANNEL_CODE = Collections.unmodifiableMap(m);
    }

    private final ConcurrentHashMap<String, Object> convoLocks = new ConcurrentHashMap<>();

    public ConversationWebhookServiceImpl(RestTemplate restTemplate,
                                          ContractorIdMapRepository contractorIdMapRepository,
                                          ConversationMapService conversationMapService,
                                          AgentHubProperties properties) {
        this.restTemplate = restTemplate;
        this.contractorIdMapRepository = contractorIdMapRepository;
        this.conversationMapService = conversationMapService;
        this.properties = properties;
    }

    @Override
    @Transactional
    public Map<String, Object> handleChatwootWebhook(Map<String, Object> payload) {
        String event = (String) payload.get("event");
        if (event == null) {
            log.warn("[ConversationWebhook] Missing event in payload: {}", payload);
            return Map.of("status", "ignored", "reason", "missing event");
        }

        Map<String, Object> account = asMap(payload.get("account"));
        Long cwAccId = account != null ? getLong(account.get("id")) : null;
        Map<String, Object> conversation = asMap(payload.get("conversation"));
        Long cwConvoId = conversation != null ? getLong(conversation.get("id")) : null;

        if (cwAccId == null || cwConvoId == null) {
            log.warn("[ConversationWebhook] Missing cwAccId or cwConvoId in payload: {}", payload);
            return Map.of("status", "ignored", "reason", "missing account.id or conversation.id");
        }

        // Cached lookup for existing row
        Optional<ConversationIdMap> existingOpt = conversationMapService.findByCwAccIdAndCwConvoId(cwAccId, cwConvoId);
        boolean isFirstMessage = existingOpt.isEmpty();

        Map<String, Object> responseBody;
        if ("message_created".equals(event)) {
            responseBody = handleMessageCreated(payload, cwAccId, cwConvoId, existingOpt.orElse(null), isFirstMessage);
        } else if ("conversation_created".equals(event)) {
            responseBody = Map.of("status", "ignored", "reason", "conversation_created from Chatwoot not used");
        } else {
            responseBody = Map.of("status", "ignored", "reason", "unsupported event: " + event);
        }

        logWrappedRequestAndResponse(payload, responseBody);
        return responseBody;
    }

    private void logWrappedRequestAndResponse(Map<String, Object> requestBody, Map<String, Object> responseBody) {
        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("request", requestBody);
        wrapper.put("response", responseBody);

        String wrapped = "\n\n\n\n\n\n\n\n\n\n" +
                "[ConversationWebhook][DEBUG WRAP] request+response=" + wrapper +
                "\n\n\n\n\n\n\n\n\n\n";
        log.info(wrapped);
    }

    private Map<String, Object> handleMessageCreated(Map<String, Object> payload,
                                                     Long cwAccId,
                                                     Long cwConvoId,
                                                     ConversationIdMap existing,
                                                     boolean isFirstMessage) {
        log.info("[ConversationWebhook] handleMessageCreated cwAccId={} cwConvoId={} isFirstMessage={}", cwAccId, cwConvoId, isFirstMessage);

        Map<String, Object> account = asMap(payload.get("account"));
        String cName = account != null ? (String) account.get("name") : null;

        Map<String, Object> inbox = asMap(payload.get("inbox"));
        String inboxName = inbox != null ? (String) inbox.get("name") : null;
        String channelCode = mapInboxNameToChannelCode(inboxName);
        String channelId = channelCode;

        Map<String, Object> conversation = asMap(payload.get("conversation"));

        String content = extractPlainContentFromConversation(payload, conversation);
        Instant messageCreatedAt = extractMessageCreatedAt(payload);

        Boolean isPrivate = getBoolean(payload.get("private"));
        String messageType = (String) payload.get("message_type"); // "incoming" or "outgoing"

        // If it's a private note and content may include HTML wrappers, take them off
        if (Boolean.TRUE.equals(isPrivate) && content != null) {
            content = stripHtmlTags(content).trim();
        }

        String sender = determineSender(messageType, isPrivate);

        // Attachments for this message come from payload
        List<String> attachmentUrls = extractAttachmentUrlsFromPayload(payload);

        Long contractorSwId;
        String contractorEmail;
        if (existing != null) {
            contractorSwId = existing.getContractorSwId();
            contractorEmail = existing.getContractorEmail();
        } else {
            ContractorIdMap contractor = contractorIdMapRepository.findByCwAccId(cwAccId)
                    .orElseThrow(() -> new IllegalStateException("No contractor_id_map row found for cw_acc_id=" + cwAccId));
            contractorSwId = contractor.getContractorSwId();
            contractorEmail = contractor.getContractorEmail();
        }

        // Extract homeowner fields from conversation meta.sender
        Map<String, Object> meta = conversation != null ? asMap(conversation.get("meta")) : null;
        Map<String, Object> senderMeta = meta != null ? asMap(meta.get("sender")) : null;
        Map<String, Object> senderAdditional = senderMeta != null ? asMap(senderMeta.get("additional_attributes")) : null;
        Map<String, Object> prechat = senderAdditional != null ? asMap(senderAdditional.get("prechat_input")) : null;

        String hName = prechat != null ? toNonBlankString(prechat.get("name")) : null;
        String hEmail = prechat != null ? toNonBlankString(prechat.get("email")) : null;
        String hPhone = prechat != null ? toNonBlankString(prechat.get("phone_number")) : null;

        if (hName == null) { hName = senderMeta != null ? (String) senderMeta.get("name") : null; }
        if (hEmail == null) { hEmail = senderMeta != null ? (String) senderMeta.get("email") : null; }
        if (hPhone == null) { hPhone = senderMeta != null ? (String) senderMeta.get("phone_number") : null; }

        if (hName == null) { hName = "null"; }
        if (hEmail == null) { hEmail = "null"; }
        if (hPhone == null) { hPhone = "null"; }

        Instant convoCreatedAt = extractConversationCreatedAt(conversation, payload);

        Long swLeadId;
        ConversationIdMap row = existing;
        if (existing == null && isFirstMessage) {
            String lockKey = cwAccId + "|" + cwConvoId;
            Object lock = convoLocks.computeIfAbsent(lockKey, k -> new Object());
            synchronized (lock) {
                try {
                    Optional<ConversationIdMap> recheck = conversationMapService.findByCwAccIdAndCwConvoId(cwAccId, cwConvoId);
                    if (recheck.isPresent()) {
                        row = recheck.get();
                        swLeadId = row.getSwLeadId();
                        channelCode = row.getChannel();
                    } else {
                        Map<String, Object> createdResponse = callSwCoreConversationCreated(payload, cName, contractorSwId, conversation, messageCreatedAt, channelId);
                        swLeadId = getLong(createdResponse.get("lead_id"));
                        if (swLeadId == null) {
                            throw new IllegalStateException("SW Core conversation_created did not return lead_id");
                        }

                        row = conversationMapService.saveNew(
                                cwAccId,
                                cwConvoId,
                                contractorSwId,
                                contractorEmail,
                                hEmail,
                                hPhone,
                                hName,
                                swLeadId,
                                channelCode,
                                convoCreatedAt
                        );
                    }
                } finally {
                    // Remove lock to prevent memory growth
                    convoLocks.remove(lockKey);
                }
            }
            swLeadId = row.getSwLeadId();
            channelCode = row.getChannel();
        } else {
            swLeadId = existing.getSwLeadId();
            channelCode = existing.getChannel();
        }

        if (row != null) {
            swLeadId = row.getSwLeadId();
            channelCode = row.getChannel();
        }

        Map<String, Object> messagePayload = new LinkedHashMap<>();
        messagePayload.put("event", "message_created");
        messagePayload.put("c_name", cName);
        messagePayload.put("c_sw_id", contractorSwId);
        messagePayload.put("created_at", messageCreatedAt != null ? messageCreatedAt.toString() : null);
        messagePayload.put("channel_id", channelId);

        if (Boolean.TRUE.equals(isPrivate)) {
            sender = "contractor";
            if (content == null) { content = "*SYSTEM MESSAGE*"; }
            else if (!content.startsWith("*SYSTEM MESSAGE*")) { content = "*SYSTEM MESSAGE* " + content; }
        } else if ("system".equals(sender)) {
            sender = "contractor";
            if (content == null) { content = "*SYSTEM MESSAGE*"; }
            else if (!content.startsWith("*SYSTEM MESSAGE*")) { content = "*SYSTEM MESSAGE* " + content; }
        }

        messagePayload.put("sender", sender);
        messagePayload.put("content", content);
        messagePayload.put("sw_lead_id", swLeadId);
        if (!attachmentUrls.isEmpty()) {
            messagePayload.put("attachments", attachmentUrls);
        }

        Map<String, Object> messageResponse = postJson(properties.getSwCoreWebhookUrl(), messagePayload);

        conversationMapService.updateUpdatedAt(cwAccId, cwConvoId,
                messageCreatedAt != null ? messageCreatedAt : Instant.now());

        return messageResponse;
    }

    private Map<String, Object> callSwCoreConversationCreated(Map<String, Object> payload,
                                                              String cName,
                                                              Long contractorSwId,
                                                              Map<String, Object> conversation,
                                                              Instant messageCreatedAt,
                                                              String channelId) {
        Map<String, Object> meta = asMap(conversation.get("meta"));
        Map<String, Object> senderMeta = asMap(meta != null ? meta.get("sender") : null);
        Map<String, Object> senderAdditional = senderMeta != null ? asMap(senderMeta.get("additional_attributes")) : null;
        Map<String, Object> prechat = senderAdditional != null ? asMap(senderAdditional.get("prechat_input")) : null;

        String hName = prechat != null ? toNonBlankString(prechat.get("name")) : null;
        String hEmail = prechat != null ? toNonBlankString(prechat.get("email")) : null;
        String hPhone = prechat != null ? toNonBlankString(prechat.get("phone_number")) : null;

        if (hName == null) { hName = (String) senderMeta.get("name"); }
        if (hEmail == null) { hEmail = (String) senderMeta.get("email"); }
        if (hPhone == null) { hPhone = (String) senderMeta.get("phone_number"); }

        if (hName == null) { hName = "null"; }
        if (hEmail == null) { hEmail = "null"; }
        if (hPhone == null) { hPhone = "null"; }

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("event", "conversation_created");
        request.put("c_name", cName);
        request.put("c_sw_id", contractorSwId);
        request.put("h_name", hName);
        request.put("h_email", hEmail);
        request.put("h_phone", hPhone);
        request.put("created_at", messageCreatedAt != null ? messageCreatedAt.toString() : payload.get("created_at"));
        request.put("channel_id", channelId);

        return postJson(properties.getSwCoreWebhookUrl(), request);
    }


    private Map<String, Object> postJson(String url, Map<String, Object> body) {
        try {
            log.info("[ConversationWebhook] POST {} body={} ", url, body);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            return restTemplate.postForObject(url, entity, Map.class);
        } catch (Exception e) {
            log.error("[ConversationWebhook] POST {} failed: {}", url, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return error;
        }
    }

    private Instant extractMessageCreatedAt(Map<String, Object> payload) {
        Object createdAt = payload.get("created_at");
        if (createdAt instanceof String) {
            try { return Instant.parse((String) createdAt); } catch (Exception ignored) {}
        }
        return null;
    }

    private Instant extractConversationCreatedAt(Map<String, Object> conversation, Map<String, Object> payload) {
        Object createdAt = conversation != null ? conversation.get("created_at") : null;
        if (createdAt instanceof Number) {
            long epochSeconds = ((Number) createdAt).longValue();
            return Instant.ofEpochSecond(epochSeconds);
        }
        Object createdStr = payload.get("created_at");
        if (createdStr instanceof String) {
            try { return Instant.parse((String) createdStr); } catch (Exception ignored) {}
        }
        return Instant.now();
    }

    private List<String> extractAttachmentUrlsFromPayload(Map<String, Object> payload) {
        List<String> urls = new ArrayList<>();
        Object topLevelAttachments = payload.get("attachments");
        if (topLevelAttachments instanceof List<?>) {
            for (Object o : (List<?>) topLevelAttachments) {
                Map<String, Object> a = asMap(o);
                if (a != null && a.get("data_url") != null) {
                    urls.add(a.get("data_url").toString());
                }
            }
        }
        return urls;
    }

    private String determineSender(String messageType, Boolean isPrivate) {
        if (Boolean.TRUE.equals(isPrivate)) {
            return "contractor";
        }
        if ("incoming".equalsIgnoreCase(messageType)) {
            return "homeowner";
        }
        if ("outgoing".equalsIgnoreCase(messageType)) {
            return "contractor";
        }
        return null;
    }

    private String mapInboxNameToChannelCode(String inboxName) {
        if (inboxName == null) return null;
        String code = INBOX_NAME_TO_CHANNEL_CODE.get(inboxName);
        if (code != null) return code;
        return inboxName.toUpperCase(Locale.ROOT);
    }

    private Map<String, Object> asMap(Object obj) {
        if (obj instanceof Map) {
            //noinspection unchecked
            return (Map<String, Object>) obj;
        }
        return null;
    }

    private Long getLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        try { return Long.parseLong(value.toString()); } catch (NumberFormatException e) { return null; }
    }

    private Boolean getBoolean(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return ((Number) value).intValue() != 0;
        if (value instanceof String) return Boolean.parseBoolean((String) value);
        return null;
    }

    private String extractPlainContentFromConversation(Map<String, Object> payload, Map<String, Object> conversation) {
        Long currentMessageId = getLong(payload.get("id"));

        if (conversation != null) {
            Object messagesObj = conversation.get("messages");
            if (messagesObj instanceof Iterable<?>) {
                for (Object msgObj : (Iterable<?>) messagesObj) {
                    Map<String, Object> msg = asMap(msgObj);
                    if (msg == null) continue;

                    Long msgId = getLong(msg.get("id"));
                    if (currentMessageId != null && !currentMessageId.equals(msgId)) {
                        continue; // only consider the current message
                    }

                    String raw = toNonBlankString(msg.get("content"));
                    if (raw != null) {
                        return raw;
                    }
                }
            }
        }

        return (String) payload.get("content");
    }

    private String toNonBlankString(Object value) {
        if (value == null) return null;
        String s = value.toString();
        return s.trim().isEmpty() ? null : s;
    }

    private String stripHtmlTags(String input) {
        if (input == null) return null;
        return input.replaceAll("<[^>]+>", "");
    }
}
