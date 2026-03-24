package com.qianyu.engine;

import com.qianyu.account.entity.Account;

/**
 * 策略接口。
 * <p>
 * 定义所有交易策略的统一接口。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface StrategyInterface {

    /**
     * 生成交易信号。
     *
     * @param marketData 市场数据
     * @param account    账户信息
     * @return 交易信号
     */
    Signal generate(MarketData marketData, Account account);

    /**
     * 获取策略名称。
     *
     * @return 策略名称
     */
    String getName();

    /**
     * 获取策略类型。
     *
     * @return 策略类型
     */
    String getType();

    /**
     * 获取策略配置。
     *
     * @return 策略配置JSON
     */
    String getConfig();

    /**
     * 初始化策略。
     *
     * @param config 策略配置JSON
     */
    void init(String config);
}