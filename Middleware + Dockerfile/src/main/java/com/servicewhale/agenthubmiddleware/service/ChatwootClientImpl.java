package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.config.AgentHubProperties;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatwootClientImpl implements ChatwootClient {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChatwootClientImpl.class);

    private final RestTemplate restTemplate;
    private final AgentHubProperties properties;

    public ChatwootClientImpl(RestTemplate restTemplate, AgentHubProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    String buildUrl(String path) {
        String base = properties.getFrontendUrl();
        if (path == null || path.isBlank()) return base;
        if (path.startsWith("/")) return base + path;
        return base + "/" + path;
    }

    @Override
    public long createAccount(String name, String website) {
        String url = buildUrl("/platform/api/v1/accounts"); // platform
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("locale", "en");
        body.put("domain", website);
        log.info("[Chatwoot][createAccount] URL={} body={}", url, body);
        Map<String, Object> responseBody = postForMap(url, body, platformHeaders());
        log.info("[Chatwoot][createAccount] response={}", responseBody);
        return ((Number) responseBody.get("id")).longValue();
    }

    @Override
    public long createUser(String name, String email, String password) {
        String url = buildUrl("/platform/api/v1/users"); // platform
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", password);
        log.info("[Chatwoot][createUser] URL={} body={}", url, body);
        Map<String, Object> responseBody = postForMap(url, body, platformHeaders());
        log.info("[Chatwoot][createUser] response={}", responseBody);
        return ((Number) responseBody.get("id")).longValue();
    }

    @Override
    public void attachUserToAccount(long accountId, long userId) {
        int superAdminUserId = properties.getSuperAdminUserId();
        log.info("[Chatwoot][attachUserToAccount] begin accountId={} contractorUserId={} superAdminUserId={}", accountId, userId, superAdminUserId);
        // Attach contractor user as agent
        attachUserToAccountWithRole(accountId, userId, "administrator");
        // Also attach super admin user as administrator so super admin key works for account-level APIs
        attachUserToAccountWithRole(accountId, superAdminUserId, "administrator");
        log.info("[Chatwoot][attachUserToAccount] completed accountId={}", accountId);
    }

    @Override
    public void attachUserToAccountWithRole(long accountId, long userId, String role) {
        String url = buildUrl("/platform/api/v1/accounts/" + accountId + "/account_users");
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", userId);
        body.put("role", role);
        log.info("[Chatwoot][attachUserToAccountWithRole] URL={} body={}", url, body);
        Map<String, Object> response = postForMap(url, body, platformHeaders());
        log.info("[Chatwoot][attachUserToAccountWithRole] response={} accountId={} userId={} role={}", response, accountId, userId, role);
    }

    @Override
    public void createWebhookSubscription(long accountId) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/webhooks"); // non-platform
        Map<String, Object> body = new HashMap<>();
        // NOTE: this is the middleware callback URL, not the Chatwoot API base. Leaving as-is.
        body.put("url", "http://ah-middleware:8080/chatwoot-webhook");
        body.put("subscriptions", List.of("message_created"));
        log.info("[Chatwoot][createWebhookSubscription] URL={} body={} (accountId={})", url, body, accountId);
        Map<String, Object> response = postForMap(url, body, superAdminHeaders());
        log.info("[Chatwoot][createWebhookSubscription] response={} accountId={}", response, accountId);
    }

    @Override
    public void createAutomationRule(long accountId, long userId) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/automation_rules"); // non-platform
        Map<String, Object> body = new HashMap<>();
        body.put("name", "Auto assign new conversations to contractor");
        body.put("description", "Auto assign new conversations from homeowners to the contractor, even if the contractor is offline");
        body.put("event_name", "conversation_created");

        Map<String, Object> condition = new HashMap<>();
        condition.put("attribute_key", "status");
        condition.put("filter_operator", "equal_to");
        condition.put("values", List.of("all"));

        Map<String, Object> action = new HashMap<>();
        action.put("action_name", "assign_agent");
        action.put("action_params", List.of(userId));

        body.put("conditions", List.of(condition));
        body.put("actions", List.of(action));
        log.info("[Chatwoot][createAutomationRule] URL={} body={} (accountId={} userId={})", url, body, accountId, userId);
        Map<String, Object> response = postForMap(url, body, superAdminHeaders());
        log.info("[Chatwoot][createAutomationRule] response={} accountId={}", response, accountId);
    }

    @Override
    public List<Map<String, Object>> listInboxes(long accountId) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/inboxes");
        log.info("[Chatwoot][listInboxes] URL={} accountId={}", url, accountId);
        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(superAdminHeaders()), Map.class);
            Map<String, Object> responseBody = response.getBody();
            log.info("[Chatwoot][listInboxes] response status={} body={}", response.getStatusCode(), responseBody);
            if (responseBody == null || !responseBody.containsKey("payload")) {
                throw new ChatwootClientException("Empty or invalid response from listInboxes", null, url, null, response.getStatusCode(), String.valueOf(responseBody));
            }
            Object payload = responseBody.get("payload");
            if (payload instanceof List) {
                //noinspection unchecked
                return (List<Map<String, Object>>) payload;
            }
            throw new ChatwootClientException("Unexpected payload type from listInboxes", null, url, null, response.getStatusCode(), String.valueOf(responseBody));
        } catch (HttpStatusCodeException ex) {
            String responseText = ex.getResponseBodyAsString();
            log.warn("[Chatwoot][listInboxes] failure url={} status={} responseBody={}", url, ex.getStatusCode(), responseText);
            throw new ChatwootClientException("Chatwoot GET listInboxes failed", ex, url, null, ex.getStatusCode(), responseText);
        } catch (Exception e) {
            log.error("[Chatwoot][listInboxes] unexpected error url={} message={}", url, e.getMessage(), e);
            throw new ChatwootClientException("Chatwoot GET listInboxes unexpected error", e, url, null, null, null);
        }
    }

    @Override
    public Map<String, Object> createInbox(long accountId,
                                           String inboxName,
                                           String businessName,
                                           String websiteUrl,
                                           String widgetColor,
                                           String welcomeTitle) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/inboxes");
        Map<String, Object> body = new HashMap<>();
        body.put("name", inboxName);
        body.put("enable_email_collect", false);
        body.put("sender_name_type", "professional");
        body.put("enable_auto_assignment", true);
        body.put("business_name", businessName);
        body.put("working_hours_enabled", false);

        Map<String, Object> channel = new HashMap<>();
        channel.put("type", "web_widget");
        channel.put("widget_color", widgetColor);
        channel.put("website_url", websiteUrl);
        channel.put("welcome_title", welcomeTitle);
        body.put("channel", channel);

        log.info("[Chatwoot][createInbox] URL={} body={} (accountId={})", url, body, accountId);
        Map<String, Object> responseBody = postForMap(url, body, superAdminHeaders());
        log.info("[Chatwoot][createInbox] response={} (accountId={})", responseBody, accountId);
        return responseBody;
    }

    @Override
    public void addAgentToInbox(long accountId, long inboxId, long userId) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/inbox_members");
        Map<String, Object> body = new HashMap<>();
        body.put("inbox_id", inboxId);
        body.put("user_ids", List.of(userId));
        log.info("[Chatwoot][addAgentToInbox] URL={} body={} (accountId={})", url, body, accountId);
        postForMap(url, body, superAdminHeaders());
    }

    @Override
    public void createInboxAutomationRule(long accountId, long inboxId, String inboxName) {
        String url = buildUrl("/api/v1/accounts/" + accountId + "/automation_rules");
        Map<String, Object> body = new HashMap<>();
        body.put("name", "Private note on conversation created (Inbox " + inboxId + ")");
        body.put("description", "Adds a private system note whenever a new conversation is created in Inbox " + inboxId);
        body.put("event_name", "conversation_created");
        body.put("active", true);

        Map<String, Object> condition = new HashMap<>();
        condition.put("attribute_key", "inbox_id");
        condition.put("filter_operator", "equal_to");
        condition.put("values", List.of(inboxId)); // send inbox id as a number
        condition.put("query_operator", null);     // explicitly include query_operator: null

        String note = "The homeowner started this conversation on your " + inboxName + " Advanced Profile. Please only sell this homeowner " + inboxName + " products.";
        Map<String, Object> action = new HashMap<>();
        action.put("action_name", "add_private_note");
        action.put("action_params", List.of(note));

        body.put("conditions", List.of(condition));
        body.put("actions", List.of(action));

        log.info("[Chatwoot][createInboxAutomationRule] URL={} body={} (accountId={})", url, body, accountId);
        postForMap(url, body, superAdminHeaders());
    }

    private Map<String, Object> postForMap(String url, Map<String, Object> body, HttpHeaders headers) {
        try {
            log.info("[Chatwoot][POST] executing url={} body={} headerKeyUsed={} ", url, body, maskKey(headers.getFirst("api_access_token")));
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
            Map<String, Object> responseBody = response.getBody();
            log.info("[Chatwoot][POST] success url={} status={} responseBody={}", url, response.getStatusCode(), responseBody);
            if (responseBody == null) {
                throw new ChatwootClientException(
                        "Empty response body from Chatwoot for POST " + url + " status=" + response.getStatusCode(),
                        null,
                        url,
                        body,
                        response.getStatusCode(),
                        null
                );
            }
            return responseBody;
        } catch (HttpStatusCodeException ex) {
            String responseText = ex.getResponseBodyAsString();
            log.warn("[Chatwoot][POST] failure url={} status={} responseBody={} bodySent={}", url, ex.getStatusCode(), responseText, body);
            throw new ChatwootClientException(
                    "Chatwoot POST failed",
                    ex,
                    url,
                    body,
                    ex.getStatusCode(),
                    (responseText == null || responseText.isBlank() ? "<empty>" : responseText)
            );
        } catch (Exception e) {
            log.error("[Chatwoot][POST] unexpected error url={} message={} bodySent={}", url, e.getMessage(), body, e);
            throw new ChatwootClientException(
                    "Chatwoot POST unexpected error",
                    e,
                    url,
                    body,
                    null,
                    null
            );
        }
    }

    private String maskKey(String key) {
        if (key == null) return "null";
        int show = Math.min(4, key.length());
        return key.substring(0, show) + "***";
    }

    private HttpHeaders baseHeaders(String apiKey) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("api_access_token", apiKey);
        return headers;
    }

    private HttpHeaders platformHeaders() { return baseHeaders(properties.getPlatformApiKey()); }
    private HttpHeaders superAdminHeaders() { return baseHeaders(properties.getSuperAdminApiKey()); }
}
