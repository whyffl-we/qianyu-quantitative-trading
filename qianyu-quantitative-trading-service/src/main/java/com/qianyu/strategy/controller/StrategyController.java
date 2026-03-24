package com.qianyu.strategy.controller;

import com.qianyu.ai.MiniMaxService;
import com.qianyu.ai.MiniMaxStreamService;
import com.qianyu.common.entity.ApiResponse;
import com.qianyu.common.entity.PageRequest;
import com.qianyu.common.entity.PageResponse;
import com.qianyu.signal.entity.vo.SignalResponse;
import com.qianyu.strategy.entity.dto.CreateStrategyRequest;
import com.qianyu.strategy.entity.dto.UpdateStrategyRequest;
import com.qianyu.strategy.entity.vo.StrategyResponse;
import com.qianyu.strategy.service.StrategyService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * 策略控制器。
 * <p>
 * 提供策略管理API。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/strategy")
public class StrategyController {

    private final StrategyService strategyService;
    private final MiniMaxService miniMaxService;
    private final MiniMaxStreamService miniMaxStreamService;

    public StrategyController(StrategyService strategyService, MiniMaxService miniMaxService,
                               MiniMaxStreamService miniMaxStreamService) {
        this.strategyService = strategyService;
        this.miniMaxService = miniMaxService;
        this.miniMaxStreamService = miniMaxStreamService;
    }

    /**
     * 分页查询策略列表。
     *
     * @param pageRequest 分页请求
     * @return 分页响应
     */
    @PostMapping("/page")
    public ApiResponse<PageResponse<StrategyResponse>> getStrategyPage(@RequestBody PageRequest pageRequest) {
        log.info("分页查询策略：currentPage={}, pageSize={}, search={}",
                pageRequest.getCurrentPage(), pageRequest.getPageSize(), pageRequest.getSearch());
        PageResponse<StrategyResponse> response = strategyService.getStrategyPage(pageRequest);
        return ApiResponse.success(response);
    }

    /**
     * 获取所有策略。
     *
     * @return 策略列表
     */
    @GetMapping
    public ApiResponse<List<StrategyResponse>> getAllStrategies() {
        log.info("获取所有策略");
        List<StrategyResponse> strategies = strategyService.getAllStrategies();
        return ApiResponse.success(strategies);
    }

    /**
     * 根据ID获取策略。
     *
     * @param id 策略ID
     * @return 策略详情
     */
    @GetMapping("/{id}")
    public ApiResponse<StrategyResponse> getStrategyById(@PathVariable("id") Long id) {
        log.info("获取策略详情：id={}", id);
        StrategyResponse strategy = strategyService.getStrategyById(id);
        if (strategy == null) {
            return ApiResponse.failure("策略不存在");
        }
        return ApiResponse.success(strategy);
    }

    /**
     * 创建策略。
     *
     * @param request 创建请求
     * @return 创建后的策略
     */
    @PostMapping
    public ApiResponse<StrategyResponse> createStrategy(@Valid @RequestBody CreateStrategyRequest request) {
        log.info("创建策略：name={}, type={}", request.getName(), request.getType());
        StrategyResponse strategy = strategyService.createStrategy(request);
        return ApiResponse.success("策略创建成功", strategy);
    }

    /**
     * 更新策略。
     *
     * @param request 更新请求
     * @return 更新后的策略
     */
    @PutMapping
    public ApiResponse<StrategyResponse> updateStrategy(@Valid @RequestBody UpdateStrategyRequest request) {
        log.info("更新策略：id={}", request.getId());
        StrategyResponse strategy = strategyService.updateStrategy(request);
        if (strategy == null) {
            return ApiResponse.failure("策略不存在");
        }
        return ApiResponse.success("策略更新成功", strategy);
    }

    /**
     * 删除策略。
     *
     * @param id 策略ID
     * @return 删除结果
     */
    @DeleteMapping
    public ApiResponse<Void> deleteStrategy(@RequestParam("id") Long id) {
        log.info("删除策略：id={}", id);
        strategyService.deleteStrategy(id);
        return ApiResponse.success("策略删除成功", null);
    }

    /**
     * 启用策略。
     *
     * @param id 策略ID
     * @return 启用结果
     */
    @PostMapping("/{id}/enable")
    public ApiResponse<Void> enableStrategy(@PathVariable("id") Long id) {
        log.info("启用策略：id={}", id);
        strategyService.enableStrategy(id);
        return ApiResponse.success("策略启用成功", null);
    }

    /**
     * 停用策略。
     *
     * @param id 策略ID
     * @return 停用结果
     */
    @PostMapping("/{id}/disable")
    public ApiResponse<Void> disableStrategy(@PathVariable("id") Long id) {
        log.info("停用策略：id={}", id);
        strategyService.disableStrategy(id);
        return ApiResponse.success("策略停用成功", null);
    }

    /**
     * 策略筛选股票。
     *
     * @param strategyId 策略ID
     * @param stockCount 筛选数量
     * @return 筛选结果
     */
    @PostMapping("/screen")
    public ApiResponse<List<SignalResponse>> screenStrategy(
            @RequestParam("strategyId") Long strategyId,
            @RequestParam(value = "stockCount", defaultValue = "10") Integer stockCount) {
        log.info("策略筛选股票：strategyId={}, stockCount={}", strategyId, stockCount);
        List<SignalResponse> signals = strategyService.screenStrategy(strategyId, stockCount);
        return ApiResponse.success(signals);
    }

    /**
     * AI生成策略。
     *
     * @param request 包含用户输入的请求
     * @return 生成的策略
     */
    @PostMapping("/generate")
    public ApiResponse<StrategyResponse> generateStrategy(@RequestBody Map<String, String> request) {
        String userInput = request.get("input");
        log.info("AI生成策略：input={}", userInput);

        try {
            String strategyJson = miniMaxService.generateStrategy(userInput);
            log.info("AI返回策略JSON：{}", strategyJson);

            // 解析JSON并创建策略
            StrategyResponse strategy = strategyService.createStrategyFromAi(strategyJson);
            return ApiResponse.success("策略生成成功", strategy);
        } catch (Exception e) {
            log.error("AI生成策略失败", e);
            return ApiResponse.failure(e.getMessage());
        }
    }

    /**
     * AI流式生成策略。
     *
     * @param request 包含用户输入的请求
     * @return SSE流
     */
    @PostMapping(value = "/generate/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateStrategyStream(@RequestBody Map<String, String> request) {
        String userInput = request.get("input");
        log.info("AI流式生成策略：input={}", userInput);

        SseEmitter emitter = new SseEmitter(300000L);  // 5分钟超时
        miniMaxStreamService.streamGenerateStrategy(userInput, emitter);
        return emitter;
    }
}