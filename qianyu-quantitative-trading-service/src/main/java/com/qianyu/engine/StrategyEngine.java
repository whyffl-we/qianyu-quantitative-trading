package com.qianyu.engine;

import com.qianyu.account.entity.Account;
import com.qianyu.account.entity.Position;
import com.qianyu.engine.ma.MaStrategy;
import com.qianyu.strategy.entity.Strategy;
import com.qianyu.strategy.repository.StrategyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 策略引擎类。
 * <p>
 * 负责加载策略、执行策略、输出交易信号。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Component
public class StrategyEngine {

    private final StrategyRepository strategyRepository;

    /**
     * 策略实例缓存。
     */
    private final Map<String, StrategyInterface> strategyCache = new HashMap<>();

    public StrategyEngine(StrategyRepository strategyRepository) {
        this.strategyRepository = strategyRepository;
    }

    /**
     * 加载所有启用的策略。
     */
    public void loadStrategies() {
        List<Strategy> strategies = strategyRepository.findByStatus(1);
        for (Strategy strategy : strategies) {
            try {
                StrategyInterface strategyInterface = createStrategy(strategy);
                if (strategyInterface != null) {
                    strategyCache.put(strategy.getType(), strategyInterface);
                    log.info("策略加载成功：{} [{}]", strategy.getName(), strategy.getType());
                }
            } catch (Exception e) {
                log.error("策略加载失败：{} [{}], error={}", strategy.getName(), strategy.getType(), e.getMessage());
            }
        }
        log.info("策略引擎加载完成，共加载{}个策略", strategyCache.size());
    }

    /**
     * 创建策略实例。
     */
    private StrategyInterface createStrategy(Strategy strategy) {
        StrategyInterface strategyInterface;
        switch (strategy.getType().toUpperCase()) {
            case "MA":
                strategyInterface = new MaStrategy();
                break;
            default:
                log.warn("未知的策略类型：{}", strategy.getType());
                return null;
        }
        strategyInterface.init(strategy.getConfig());
        return strategyInterface;
    }

    /**
     * 执行策略生成信号。
     *
     * @param marketData 市场数据
     * @param account    账户信息
     * @param positions  持仓列表
     * @return 交易信号列表
     */
    public List<Signal> execute(MarketData marketData, Account account, List<Position> positions) {
        List<Signal> signals = new ArrayList<>();

        // 加载启用的策略
        if (strategyCache.isEmpty()) {
            loadStrategies();
        }

        // 遍历所有策略生成信号
        for (Map.Entry<String, StrategyInterface> entry : strategyCache.entrySet()) {
            try {
                StrategyInterface strategy = entry.getValue();
                Signal signal = strategy.generate(marketData, account);
                if (signal != null && !"HOLD".equals(signal.getAction())) {
                    signals.add(signal);
                    log.info("策略[{}]生成信号：{} {} {}",
                            strategy.getName(), signal.getAction(), signal.getCode(), signal.getRatio());
                }
            } catch (Exception e) {
                log.error("策略执行异常：{} error={}", entry.getKey(), e.getMessage());
            }
        }

        return signals;
    }

    /**
     * 执行指定类型的策略。
     *
     * @param strategyType 策略类型
     * @param marketData    市场数据
     * @param account       账户信息
     * @return 交易信号
     */
    public Signal executeStrategy(String strategyType, MarketData marketData, Account account) {
        StrategyInterface strategy = strategyCache.get(strategyType);
        if (strategy == null) {
            log.warn("策略未找到：{}", strategyType);
            return Signal.hold(marketData.getCode(), marketData.getName(), strategyType);
        }
        return strategy.generate(marketData, account);
    }

    /**
     * 获取所有已加载的策略。
     *
     * @return 策略列表
     */
    public Map<String, StrategyInterface> getLoadedStrategies() {
        return new HashMap<>(strategyCache);
    }

    /**
     * 刷新策略缓存。
     */
    public void refresh() {
        strategyCache.clear();
        loadStrategies();
    }
}
