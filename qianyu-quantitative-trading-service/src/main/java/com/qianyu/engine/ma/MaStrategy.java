package com.qianyu.engine.ma;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.account.entity.Account;
import com.qianyu.engine.MarketData;
import com.qianyu.engine.Signal;
import com.qianyu.engine.StrategyInterface;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * MA均线策略实现类。
 * <p>
 * 实现5日/20日均线交叉策略：
 * - 5日均线上穿20日均线买入
 * - 5日均线下穿20日均线卖出
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
public class MaStrategy implements StrategyInterface {

    private static final String STRATEGY_TYPE = "MA";

    /**
     * 短期均线周期。
     */
    private int shortPeriod = 5;

    /**
     * 长期均线周期。
     */
    private int longPeriod = 20;

    /**
     * 止损比例。
     */
    private BigDecimal stopLossRatio = new BigDecimal("0.05");

    /**
     * 止盈比例。
     */
    private BigDecimal takeProfitRatio = new BigDecimal("0.15");

    /**
     * 交易比例。
     */
    private BigDecimal tradeRatio = new BigDecimal("0.25");

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Signal generate(MarketData marketData, Account account) {
        if (marketData == null || marketData.getHistoryKlines() == null) {
            log.warn("MA策略执行失败：市场数据为空");
            return Signal.hold(marketData.getCode(), marketData.getName(), STRATEGY_TYPE);
        }

        List<MarketData.KlineItem> klines = marketData.getHistoryKlines();
        if (klines.size() < longPeriod) {
            log.warn("MA策略执行失败：K线数据不足，need={}, actual={}", longPeriod, klines.size());
            return Signal.hold(marketData.getCode(), marketData.getName(), STRATEGY_TYPE);
        }

        // 计算短期均线
        BigDecimal shortMa = calculateMa(klines, shortPeriod);
        // 计算长期均线
        BigDecimal longMa = calculateMa(klines, longPeriod);
        // 计算前一日短期均线
        BigDecimal prevShortMa = calculatePrevMa(klines, shortPeriod);
        // 计算前一日长期均线
        BigDecimal prevLongMa = calculatePrevMa(klines, longPeriod);

        if (shortMa == null || longMa == null || prevShortMa == null || prevLongMa == null) {
            return Signal.hold(marketData.getCode(), marketData.getName(), STRATEGY_TYPE);
        }

        BigDecimal currentPrice = marketData.getCurrentPrice();

        // 买入信号：短期均线上穿长期均线，且当前价在短期均线上方
        if (prevShortMa.compareTo(prevLongMa) <= 0 && shortMa.compareTo(longMa) > 0) {
            log.info("MA策略买入信号：{} [{}], shortMa={}, longMa={}",
                    marketData.getName(), marketData.getCode(), shortMa, longMa);
            return Signal.buy(marketData.getCode(), marketData.getName(), tradeRatio, STRATEGY_TYPE);
        }

        // 卖出信号：短期均线下穿长期均线
        if (prevShortMa.compareTo(prevLongMa) >= 0 && shortMa.compareTo(longMa) < 0) {
            log.info("MA策略卖出信号：{} [{}], shortMa={}, longMa={}",
                    marketData.getName(), marketData.getCode(), shortMa, longMa);
            return Signal.sell(marketData.getCode(), marketData.getName(), tradeRatio, STRATEGY_TYPE);
        }

        // 止损信号：价格下跌超过止损比例
        if (account != null && account.getCash() != null) {
            BigDecimal costPrice = getCostPrice(account, marketData.getCode());
            if (costPrice != null && costPrice.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal lossRatio = currentPrice.subtract(costPrice).divide(costPrice, 4, RoundingMode.HALF_UP).abs();
                if (lossRatio.compareTo(stopLossRatio) > 0 && currentPrice.compareTo(costPrice) < 0) {
                    log.info("MA策略止损信号：{} [{}], lossRatio={}",
                            marketData.getName(), marketData.getCode(), lossRatio);
                    return Signal.sell(marketData.getCode(), marketData.getName(), BigDecimal.ONE, STRATEGY_TYPE);
                }
            }
        }

        return Signal.hold(marketData.getCode(), marketData.getName(), STRATEGY_TYPE);
    }

    /**
     * 计算均线值。
     */
    private BigDecimal calculateMa(List<MarketData.KlineItem> klines, int period) {
        if (klines.size() < period) {
            return null;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = klines.size() - period; i < klines.size(); i++) {
            sum = sum.add(klines.get(i).getClose());
        }
        return sum.divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
    }

    /**
     * 计算前一日均线值。
     */
    private BigDecimal calculatePrevMa(List<MarketData.KlineItem> klines, int period) {
        if (klines.size() < period + 1) {
            return null;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = klines.size() - period - 1; i < klines.size() - 1; i++) {
            sum = sum.add(klines.get(i).getClose());
        }
        return sum.divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
    }

    /**
     * 获取持仓成本价。
     */
    private BigDecimal getCostPrice(Account account, String code) {
        // 这个方法需要从持仓数据中获取
        // 暂时返回null，实际实现中需要查询持仓表
        return null;
    }

    @Override
    public String getName() {
        return "均线策略";
    }

    @Override
    public String getType() {
        return STRATEGY_TYPE;
    }

    @Override
    public String getConfig() {
        return String.format(
                "{\"shortPeriod\":%d,\"longPeriod\":%d,\"stopLossRatio\":%s,\"takeProfitRatio\":%s,\"tradeRatio\":%s}",
                shortPeriod, longPeriod, stopLossRatio, takeProfitRatio, tradeRatio);
    }

    @Override
    public void init(String config) {
        try {
            if (config != null && !config.isEmpty()) {
                JsonNode jsonNode = objectMapper.readTree(config);
                if (jsonNode.has("shortPeriod")) {
                    this.shortPeriod = jsonNode.get("shortPeriod").asInt();
                }
                if (jsonNode.has("longPeriod")) {
                    this.longPeriod = jsonNode.get("longPeriod").asInt();
                }
                if (jsonNode.has("stopLossRatio")) {
                    this.stopLossRatio = new BigDecimal(jsonNode.get("stopLossRatio").asText());
                }
                if (jsonNode.has("takeProfitRatio")) {
                    this.takeProfitRatio = new BigDecimal(jsonNode.get("takeProfitRatio").asText());
                }
                if (jsonNode.has("tradeRatio")) {
                    this.tradeRatio = new BigDecimal(jsonNode.get("tradeRatio").asText());
                }
            }
        } catch (Exception e) {
            log.error("MA策略配置解析失败：{}", e.getMessage());
        }
    }
}