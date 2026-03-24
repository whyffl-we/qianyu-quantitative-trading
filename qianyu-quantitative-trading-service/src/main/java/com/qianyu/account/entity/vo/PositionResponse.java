package com.qianyu.account.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 持仓响应VO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionResponse {

    /**
     * 持仓ID。
     */
    private Long id;

    /**
     * 账户ID。
     */
    @JsonProperty("account_id")
    private Long accountId;

    /**
     * 股票代码。
     */
    @JsonProperty("code")
    private String code;

    /**
     * 股票名称。
     */
    @JsonProperty("name")
    private String name;

    /**
     * 持仓数量。
     */
    @JsonProperty("volume")
    private Integer volume;

    /**
     * 成本价。
     */
    @JsonProperty("cost_price")
    private BigDecimal costPrice;

    /**
     * 总成本。
     */
    @JsonProperty("cost_amount")
    private BigDecimal costAmount;

    /**
     * 当前价格。
     */
    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    /**
     * 市值。
     */
    @JsonProperty("market_value")
    private BigDecimal marketValue;

    /**
     * 盈亏金额。
     */
    @JsonProperty("profit_loss")
    private BigDecimal profitLoss;

    /**
     * 盈亏比例。
     */
    @JsonProperty("profit_loss_ratio")
    private BigDecimal profitLossRatio;
}