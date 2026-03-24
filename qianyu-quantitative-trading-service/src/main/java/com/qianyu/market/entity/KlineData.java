package com.qianyu.market.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * K线数据响应VO。
 * <p>
 * 用于返回K线图数据。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KlineData {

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
     * K线类型：day-日线，week-周线，month-月线，minute-分钟线。
     */
    private String type;

    /**
     * K线数据列表。
     */
    private List<KlineItem> data;

    /**
     * K线数据项。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KlineItem {
        /**
         * 时间戳/日期。
         */
        private String time;

        /**
         * 开盘价。
         */
        private BigDecimal open;

        /**
         * 收盘价。
         */
        private BigDecimal close;

        /**
         * 最高价。
         */
        private BigDecimal high;

        /**
         * 最低价。
         */
        private BigDecimal low;

        /**
         * 成交量。
         */
        private Long volume;

        /**
         * 成交额。
         */
        private BigDecimal amount;
    }
}