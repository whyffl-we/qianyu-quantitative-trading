package com.qianyu.account.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 账户响应VO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {

    /**
     * 账户ID。
     */
    private Long id;

    /**
     * 账户名称。
     */
    private String name;

    /**
     * 账户日期。
     */
    private LocalDate date;

    /**
     * 可用资金。
     */
    @JsonProperty("cash")
    private BigDecimal cash;

    /**
     * 总资产。
     */
    @JsonProperty("total_asset")
    private BigDecimal totalAsset;

    /**
     * 持仓市值。
     */
    @JsonProperty("market_value")
    private BigDecimal marketValue;

    /**
     * 盈亏金额。
     */
    @JsonProperty("profit_loss")
    private BigDecimal profitLoss;

    /**
     * 收益率。
     */
    @JsonProperty("profit_rate")
    private BigDecimal profitRate;
}