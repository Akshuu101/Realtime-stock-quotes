package com.realtime_stock_quotes.shedular;

import java.util.Random;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.realtime_stock_quotes.entity.Stock;
import com.realtime_stock_quotes.service.StockService;
import com.realtime_stock_quotes.websocket.StockWebSocketHandler;

@Component
public class StockPriceScheduler {

    private final StockService service;
    private final StockWebSocketHandler handler;
    private final Random random = new Random();

    public StockPriceScheduler(StockService service,
                               StockWebSocketHandler handler) {
        this.service = service;
        this.handler = handler;
    }

    @Scheduled(fixedRate = 5000)
    public void updatePrice() {
        double price = 140 + random.nextInt(20);
        Stock stock = service.updatePrice("AAPL", price);
        handler.pushUpdate("AAPL", stock);
    }
}
