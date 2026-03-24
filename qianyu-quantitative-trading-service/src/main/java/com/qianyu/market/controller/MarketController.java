package com.qianyu.market.controller;

import com.qianyu.common.entity.ApiResponse;
import com.qianyu.market.entity.KlineData;
import com.qianyu.market.entity.RealtimeQuote;
import com.qianyu.market.service.MarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行情控制器。
 * <p>
 * 提供行情数据API，包括K线和实时行情。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/market")
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    /**
     * 获取K线数据。
     *
     * @param code 股票代码
     * @param type K线类型：day-日线，week-周线，month-月线，minute-分钟
     * @return K线数据
     */
    @GetMapping("/kline")
    public ApiResponse<KlineData> getKline(
            @RequestParam("code") String code,
            @RequestParam(value = "type", defaultValue = "day") String type) {
        log.info("获取K线：code={}, type={}", code, type);
        KlineData klineData = marketService.getKline(code, type);
        return ApiResponse.success(klineData);
    }

    /**
     * 获取实时行情。
     *
     * @param code 股票代码
     * @return 实时行情
     */
    @GetMapping("/realtime")
    public ApiResponse<RealtimeQuote> getRealtime(@RequestParam("code") String code) {
        log.info("获取实时行情：code={}", code);
        RealtimeQuote quote = marketService.getRealtimeQuote(code);
        return ApiResponse.success(quote);
    }

    /**
     * 批量获取实时行情。
     *
     * @param codes 股票代码列表
     * @return 实时行情列表
     */
    @PostMapping("/realtime/batch")
    public ApiResponse<List<RealtimeQuote>> getRealtimeBatch(@RequestBody List<String> codes) {
        log.info("批量获取实时行情：codes={}", codes);
        List<RealtimeQuote> quotes = marketService.getRealtimeQuotes(codes);
        return ApiResponse.success(quotes);
    }
}