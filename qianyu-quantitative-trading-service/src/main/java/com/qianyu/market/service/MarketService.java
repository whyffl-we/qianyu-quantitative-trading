package com.qianyu.market.service;

import com.qianyu.market.entity.KlineData;
import com.qianyu.market.entity.MarketData;
import com.qianyu.market.entity.RealtimeQuote;

import java.math.BigDecimal;
import java.util.List;

/**
 * 行情服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface MarketService {

    /**
     * 获取K线数据。
     *
     * @param code 股票代码
     * @param type K线类型：day-日线，week-周线，month-月线，minute-分钟
     * @return K线数据
     */
    KlineData getKline(String code, String type);

    /**
     * 获取实时行情。
     *
     * @param code 股票代码
     * @return 实时行情
     */
    RealtimeQuote getRealtimeQuote(String code);

    /**
     * 获取实时行情列表。
     *
     * @param codes 股票代码列表
     * @return 实时行情列表
     */
    List<RealtimeQuote> getRealtimeQuotes(List<String> codes);

    /**
     * 获取历史行情数据。
     *
     * @param code 股票代码
     * @param days 天数
     * @return 历史行情列表
     */
    List<MarketData> getHistoryData(String code, int days);

    /**
     * 获取所有A股实时行情。
     *
     * @return 实时行情列表
     */
    List<RealtimeQuote> getAllStocksRealtime();

    /**
     * 搜索股票实时行情。
     *
     * @param keyword 关键词（代码或名称）
     * @return 实时行情列表
     */
    List<RealtimeQuote> searchStocksRealtime(String keyword);
}