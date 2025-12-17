package com.realtime_stock_quotes.websocket;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.realtime_stock_quotes.entity.Stock;
import com.realtime_stock_quotes.service.StockService;

@Component
public class StockWebSocketHandler extends TextWebSocketHandler {

    private final SubscriptionManager manager;
    private final StockService service;

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public StockWebSocketHandler(SubscriptionManager manager,
                                 StockService service) {
        this.manager = manager;
        this.service = service;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {

        JsonNode json = mapper.readTree(message.getPayload());

        Set<String> symbols = mapper.convertValue(
                json.get("symbols"),
                new TypeReference<Set<String>>() {}
        );

        manager.subscribe(session.getId(), symbols);

        // Send initial snapshot safely
        for (String symbol : symbols) {
            Stock stock = service.getOrCreateStock(symbol);
            send(session, stock);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        manager.removeClient(session.getId());
        sessions.remove(session.getId());
    }

    public void pushUpdate(String symbol, Stock stock) {
        manager.getAllSubscriptions().forEach((id, symbols) -> {
            if (symbols.contains(symbol)) {
                WebSocketSession s = sessions.get(id);
                if (s != null && s.isOpen()) {
                    send(s, stock);
                }
            }
        });
    }

    private void send(WebSocketSession session, Stock stock) {
        try {
            session.sendMessage(
                new TextMessage(mapper.writeValueAsString(stock))
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
