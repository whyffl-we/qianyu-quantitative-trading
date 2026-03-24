package com.qianyu.strategy.service;

import com.qianyu.common.entity.PageRequest;
import com.qianyu.common.entity.PageResponse;
import com.qianyu.signal.entity.vo.SignalResponse;
import com.qianyu.strategy.entity.dto.CreateStrategyRequest;
import com.qianyu.strategy.entity.dto.UpdateStrategyRequest;
import com.qianyu.strategy.entity.vo.StrategyResponse;

import java.util.List;

/**
 * 策略服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface StrategyService {

    /**
     * 分页查询策略列表。
     */
    PageResponse<StrategyResponse> getStrategyPage(PageRequest pageRequest);

    /**
     * 获取所有策略。
     */
    List<StrategyResponse> getAllStrategies();

    /**
     * 根据ID获取策略。
     */
    StrategyResponse getStrategyById(Long id);

    /**
     * 创建策略。
     */
    StrategyResponse createStrategy(CreateStrategyRequest request);

    /**
     * 更新策略。
     */
    StrategyResponse updateStrategy(UpdateStrategyRequest request);

    /**
     * 删除策略。
     */
    void deleteStrategy(Long id);

    /**
     * 启用策略。
     */
    void enableStrategy(Long id);

    /**
     * 停用策略。
     */
    void disableStrategy(Long id);

    /**
     * 策略筛选股票。
     */
    List<SignalResponse> screenStrategy(Long strategyId, int limit);

    /**
     * 根据AI返回的JSON创建策略。
     */
    StrategyResponse createStrategyFromAi(String strategyJson);
}