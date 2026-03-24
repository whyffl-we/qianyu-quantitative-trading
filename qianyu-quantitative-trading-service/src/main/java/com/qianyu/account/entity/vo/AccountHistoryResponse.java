package com.qianyu.account.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 账户历史盈亏响应。
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountHistoryResponse {

    @JsonProperty("date")
    private String date;

    @JsonProperty("totalAsset")
    private BigDecimal totalAsset;

    @JsonProperty("profitLoss")
    private BigDecimal profitLoss;

    @JsonProperty("profitRate")
    private BigDecimal profitRate;
}
