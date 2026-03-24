package com.qianyu.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 策略引擎市场数据。
 * <p>
 * 封装策略执行所需的市场数据。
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
     * 股票代码。
     */
    private String code;

    /**
     * 股票名称。
     */
    private String name;

    /**
     * 当前价格。
     */
    private BigDecimal currentPrice;

    /**
     * 开盘价。
     */
    private BigDecimal openPrice;

    /**
     * 最高价。
     */
    private BigDecimal highPrice;

    /**
     * 最低价。
     */
    private BigDecimal lowPrice;

    /**
     * 收盘价。
     */
    private BigDecimal closePrice;

    /**
     * 成交量。
     */
    private Long volume;

    /**
     * 成交额。
     */
    private BigDecimal amount;

    /**
     * 涨跌额。
     */
    private BigDecimal change;

    /**
     * 涨跌幅。
     */
    private BigDecimal changeRatio;

    /**
     * 昨收价。
     */
    private BigDecimal preClose;

    /**
     * 历史K线数据（用于计算指标）。
     */
    private List<KlineItem> historyKlines;

    /**
     * K线数据项。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KlineItem {
        private String date;
        private BigDecimal open;
        private BigDecimal close;
        private BigDecimal high;
        private BigDecimal low;
        private Long volume;
        private BigDecimal amount;

        /**
         * 计算MA均线值。
         */
        public BigDecimal getMa(List<KlineItem> klines, int period) {
            if (klines == null || klines.size() < period) {
                return null;
            }
            BigDecimal sum = BigDecimal.ZERO;
            for (int i = klines.size() - period; i < klines.size(); i++) {
                sum = sum.add(klines.get(i).getClose());
            }
            return sum.divide(BigDecimal.valueOf(period), 4, java.math.RoundingMode.HALF_UP);
        }
    }
}