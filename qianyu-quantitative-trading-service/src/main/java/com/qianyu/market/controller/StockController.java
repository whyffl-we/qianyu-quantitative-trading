package com.qianyu.market.controller;

import com.qianyu.common.entity.ApiResponse;
import com.qianyu.market.entity.RealtimeQuote;
import com.qianyu.market.service.MarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 股票控制器。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final MarketService marketService;

    public StockController(MarketService marketService) {
        this.marketService = marketService;
    }

    /**
     * 获取所有股票实时行情。
     *
     * @return 股票实时行情列表
     */
    @GetMapping("/list")
    public ApiResponse<List<RealtimeQuote>> getStockList() {
        log.info("获取股票列表");
        List<RealtimeQuote> stocks = marketService.getAllStocksRealtime();
        return ApiResponse.success(stocks);
    }

    /**
     * 搜索股票实时行情。
     *
     * @param keyword 关键词（代码或名称）
     * @return 股票实时行情列表
     */
    @GetMapping("/search")
    public ApiResponse<List<RealtimeQuote>> searchStock(@RequestParam(required = false) String keyword) {
        log.info("搜索股票，keyword={}", keyword);
        List<RealtimeQuote> stocks = marketService.searchStocksRealtime(keyword);
        return ApiResponse.success(stocks);
    }
}
