package com.qianyu.simulation.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 模拟交易记录响应VO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimulationRecordResponse {

    /**
     * 记录ID。
     */
    private Long id;

    /**
     * 账户ID。
     */
    @JsonProperty("account_id")
    private Long accountId;

    /**
     * 交易日期。
     */
    @JsonProperty("trade_date")
    private String tradeDate;

    /**
     * 股票代码。
     */
    private String code;

    /**
     * 股票名称。
     */
    private String name;

    /**
     * 交易方向。
     */
    private String direction;

    /**
     * 成交价格。
     */
    private BigDecimal price;

    /**
     * 成交数量。
     */
    private Integer volume;

    /**
     * 成交金额。
     */
    private BigDecimal amount;

    /**
     * 已实现盈亏。
     */
    @JsonProperty("realized_profit")
    private BigDecimal realizedProfit;

    /**
     * 备注。
     */
    private String remark;
}