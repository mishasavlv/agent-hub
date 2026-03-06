package com.servicewhale.agenthubmiddleware.service;

import java.util.List;
import java.util.Map;

public interface ChatwootClient {

    long createAccount(String name, String website);

    long createUser(String name, String email, String password);

    void attachUserToAccount(long accountId, long userId);

    void attachUserToAccountWithRole(long accountId, long userId, String role);

    void createWebhookSubscription(long accountId);

    void createAutomationRule(long accountId, long userId);

    List<Map<String, Object>> listInboxes(long accountId);

    Map<String, Object> createInbox(long accountId,
                                    String inboxName,
                                    String businessName,
                                    String websiteUrl,
                                    String widgetColor,
                                    String welcomeTitle);

    void addAgentToInbox(long accountId, long inboxId, long userId);

    void createInboxAutomationRule(long accountId, long inboxId, String inboxName);
}
