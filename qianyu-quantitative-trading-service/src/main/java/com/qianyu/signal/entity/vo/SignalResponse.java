package com.qianyu.signal.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 股票信号响应VO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignalResponse {

    /**
     * 排名。
     */
    private Integer rank;

    /**
     * 股票代码。
     */
    private String code;

    /**
     * 股票名称。
     */
    private String name;

    /**
     * 信号：BUY/SELL。
     */
    private String action;

    /**
     * 建议仓位比例。
     */
    private BigDecimal ratio;

    /**
     * 信号原因。
     */
    private String reason;

    /**
     * 参考价格。
     */
    @JsonProperty("price_hint")
    private BigDecimal priceHint;

    /**
     * 评分。
     */
    private BigDecimal score;
}