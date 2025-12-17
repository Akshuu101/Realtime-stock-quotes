package com.realtime_stock_quotes.websocket;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class SubscriptionManager {

    private final Map<String, Set<String>> subscriptions = new ConcurrentHashMap<>();

    public void subscribe(String sessionId, Set<String> symbols) {
        subscriptions
            .computeIfAbsent(sessionId, k -> ConcurrentHashMap.newKeySet())
            .addAll(symbols);
    }

    // ✅ REQUIRED METHOD (fixes your error)
    public void removeClient(String sessionId) {
        subscriptions.remove(sessionId);
    }

    public Map<String, Set<String>> getAllSubscriptions() {
        return subscriptions;
    }
}
