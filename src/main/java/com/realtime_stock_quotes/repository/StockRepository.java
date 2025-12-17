package com.realtime_stock_quotes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.realtime_stock_quotes.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, String> {
}
