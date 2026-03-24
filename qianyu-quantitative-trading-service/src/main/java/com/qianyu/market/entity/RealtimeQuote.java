package com.qianyu.market.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 实时行情响应VO。
 * <p>
 * 用于返回股票实时行情数据。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RealtimeQuote {

    /**
     * 股票代码。
     */
    @JsonProperty("stock_code")
    private String stockCode;

    /**
     * 股票名称。
     */
    @JsonProperty("stock_name")
    private String stockName;

    /**
     * 当前价格。
     */
    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    /**
     * 涨跌额。
     */
    private BigDecimal change;

    /**
     * 涨跌幅。
     */
    @JsonProperty("change_ratio")
    private BigDecimal changeRatio;

    /**
     * 开盘价。
     */
    @JsonProperty("open_price")
    private BigDecimal openPrice;

    /**
     * 最高价。
     */
    @JsonProperty("high_price")
    private BigDecimal highPrice;

    /**
     * 最低价。
     */
    @JsonProperty("low_price")
    private BigDecimal lowPrice;

    /**
     * 成交量。
     */
    private Long volume;

    /**
     * 成交额。
     */
    private BigDecimal amount;

    /**
     * 昨收价。
     */
    @JsonProperty("pre_close")
    private BigDecimal preClose;

    /**
     * 时间。
     */
    private String time;
}