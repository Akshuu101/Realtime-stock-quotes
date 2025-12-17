package com.realtime_stock_quotes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtime_stock_quotes.entity.Stock;
import com.realtime_stock_quotes.repository.StockRepository;

@Service
public class StockService {

    private final StockRepository repository;

    public StockService(StockRepository repository) {
        this.repository = repository;
    }

    // Get stock or create if not exists (SAFE)
    public Stock getOrCreateStock(String symbol) {
        return repository.findById(symbol)
                .orElseGet(() -> {
                    Stock stock = new Stock();
                    stock.setSymbol(symbol);
                    stock.setPrice(150);
                    stock.setChange(0);
                    return repository.save(stock);
                });
    }

    @Transactional
    public Stock updatePrice(String symbol, double newPrice) {
        Stock stock = getOrCreateStock(symbol);

        double oldPrice = stock.getPrice();
        stock.setPrice(newPrice);
        stock.setChange(newPrice - oldPrice);

        return repository.save(stock);
    }
}
