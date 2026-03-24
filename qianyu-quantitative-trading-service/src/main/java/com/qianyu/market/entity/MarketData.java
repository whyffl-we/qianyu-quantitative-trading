package com.qianyu.market.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 行情数据实体类。
 * <p>
 * 存储股票的行情信息，包括K线数据和实时行情。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketData {

    /**
     * 主键ID。
     */
    private Long id;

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
     * 交易日期。
     */
    @JsonProperty("trade_date")
    private LocalDateTime tradeDate;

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
     * 收盘价。
     */
    @JsonProperty("close_price")
    private BigDecimal closePrice;

    /**
     * 成交量。
     */
    @JsonProperty("volume")
    private Long volume;

    /**
     * 成交额。
     */
    @JsonProperty("amount")
    private BigDecimal amount;

    /**
     * 涨跌额。
     */
    @JsonProperty("change")
    private BigDecimal change;

    /**
     * 涨跌幅。
     */
    @JsonProperty("change_ratio")
    private BigDecimal changeRatio;

    /**
     * 当前价格（实时行情用）。
     */
    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    /**
     * 创建时间。
     */
    @JsonProperty("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间。
     */
    @JsonProperty("updated_time")
    private LocalDateTime updatedTime;
}
