package com.servicewhale.agenthubmiddleware.service;

import java.util.Map;

public interface ConversationWebhookService {

    Map<String, Object> handleChatwootWebhook(Map<String, Object> payload);
}

