package com.qianyu.market.service.impl;

import com.qianyu.market.entity.Stock;
import com.qianyu.market.repository.StockRepository;
import com.qianyu.market.service.StockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 股票服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;

    public StockServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    @Override
    public List<Stock> searchStocks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return stockRepository.findAll();
        }
        return stockRepository.searchByKeyword(keyword.trim());
    }
}
