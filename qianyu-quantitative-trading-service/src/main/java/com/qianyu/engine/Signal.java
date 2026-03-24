package com.qianyu.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 交易信号类。
 * <p>
 * 策略引擎生成的买卖信号。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Signal {

    /**
     * 信号动作：BUY-买入，SELL-卖出，HOLD-持有。
     */
    private String action;

    /**
     * 股票代码。
     */
    private String code;

    /**
     * 股票名称。
     */
    private String name;

    /**
     * 交易比例（0.0-1.0）。
     */
    private BigDecimal ratio;

    /**
     * 信号强度（0-100）。
     */
    private Integer strength;

    /**
     * 信号描述。
     */
    private String message;

    /**
     * 策略类型。
     */
    private String strategyType;

    /**
     * 生成时间。
     */
    private Long timestamp;

    public static Signal buy(String code, String name, BigDecimal ratio, String strategyType) {
        return Signal.builder()
                .action("BUY")
                .code(code)
                .name(name)
                .ratio(ratio)
                .strategyType(strategyType)
                .timestamp(System.currentTimeMillis())
                .message(String.format("买入信号：%s [%s]", name, code))
                .build();
    }

    public static Signal sell(String code, String name, BigDecimal ratio, String strategyType) {
        return Signal.builder()
                .action("SELL")
                .code(code)
                .name(name)
                .ratio(ratio)
                .strategyType(strategyType)
                .timestamp(System.currentTimeMillis())
                .message(String.format("卖出信号：%s [%s]", name, code))
                .build();
    }

    public static Signal hold(String code, String name, String strategyType) {
        return Signal.builder()
                .action("HOLD")
                .code(code)
                .name(name)
                .ratio(BigDecimal.ZERO)
                .strategyType(strategyType)
                .timestamp(System.currentTimeMillis())
                .message(String.format("持有信号：%s [%s]", name, code))
                .build();
    }
}