package com.qianyu.simulation.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 模拟交易记录请求DTO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulationRecordRequest {

    /**
     * 账户ID。
     */
    @JsonProperty("account_id")
    private Long accountId;

    /**
     * 交易日期。
     */
    @NotNull(message = "交易日期不能为空")
    @JsonProperty("trade_date")
    private String tradeDate;

    /**
     * 股票代码。
     */
    @NotBlank(message = "股票代码不能为空")
    private String code;

    /**
     * 股票名称。
     */
    private String name;

    /**
     * 交易方向：BUY/SELL。
     */
    @NotBlank(message = "交易方向不能为空")
    private String direction;

    /**
     * 成交价格。
     */
    @NotNull(message = "成交价格不能为空")
    private BigDecimal price;

    /**
     * 成交数量。
     */
    @NotNull(message = "成交数量不能为空")
    private Integer volume;

    /**
     * 备注。
     */
    private String remark;
}