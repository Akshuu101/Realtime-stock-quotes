package com.realtime_stock_quotes;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.realtime_stock_quotes.entity.Stock;
import com.realtime_stock_quotes.repository.StockRepository;

@SpringBootApplication
@EnableScheduling
public class RealtimeStockQuotesApplication implements CommandLineRunner {

    private final StockRepository repository;

    public RealtimeStockQuotesApplication(StockRepository repository) {
        this.repository = repository;
    }

    public static void main(String[] args) {
        SpringApplication.run(RealtimeStockQuotesApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (!repository.existsById("AAPL")) {
            Stock stock = new Stock();
            stock.setSymbol("AAPL");
            stock.setPrice(150);
            stock.setChange(0);
            repository.save(stock);
            System.out.println("✅ AAPL stock inserted");
        }

        System.out.println("🚀 WebSocket running at ws://localhost:8094/quotes");
    }
    
}
