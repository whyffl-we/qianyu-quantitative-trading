package com.qianyu.strategy.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.account.entity.Account;
import com.qianyu.common.entity.PageRequest;
import com.qianyu.common.entity.PageResponse;
import com.qianyu.engine.MarketData;
import com.qianyu.engine.Signal;
import com.qianyu.engine.StrategyEngine;
import com.qianyu.market.service.MarketService;
import com.qianyu.signal.entity.vo.SignalResponse;
import com.qianyu.strategy.entity.Strategy;
import com.qianyu.strategy.entity.dto.CreateStrategyRequest;
import com.qianyu.strategy.entity.dto.UpdateStrategyRequest;
import com.qianyu.strategy.entity.vo.StrategyResponse;
import com.qianyu.strategy.repository.StrategyRepository;
import com.qianyu.strategy.service.StrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 策略服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class StrategyServiceImpl implements StrategyService {

    private final StrategyRepository strategyRepository;
    private final StrategyEngine strategyEngine;
    private final MarketService marketService;
    private final ObjectMapper objectMapper;

    private static final Map<String, String> DEFAULT_STOCKS = new ConcurrentHashMap<>();

    static {
        DEFAULT_STOCKS.put("600000", "浦发银行");
        DEFAULT_STOCKS.put("600036", "招商银行");
        DEFAULT_STOCKS.put("600519", "贵州茅台");
        DEFAULT_STOCKS.put("601318", "中国平安");
        DEFAULT_STOCKS.put("601398", "工商银行");
        DEFAULT_STOCKS.put("000001", "平安银行");
        DEFAULT_STOCKS.put("000002", "万科A");
        DEFAULT_STOCKS.put("000858", "五粮液");
        DEFAULT_STOCKS.put("002594", "比亚迪");
        DEFAULT_STOCKS.put("300750", "宁德时代");
    }

    public StrategyServiceImpl(StrategyRepository strategyRepository, StrategyEngine strategyEngine, MarketService marketService) {
        this.strategyRepository = strategyRepository;
        this.strategyEngine = strategyEngine;
        this.marketService = marketService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public PageResponse<StrategyResponse> getStrategyPage(PageRequest pageRequest) {
        org.springframework.data.domain.PageRequest springPageRequest = org.springframework.data.domain.PageRequest.of(pageRequest.getCurrentPage() - 1, pageRequest.getPageSize());
        Page<Strategy> resultPage = strategyRepository.findAll(springPageRequest);

        List<StrategyResponse> responses = resultPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return PageResponse.of(
                (int) resultPage.getTotalElements(),
                pageRequest.getCurrentPage(),
                pageRequest.getPageSize(),
                responses
        );
    }

    @Override
    public List<StrategyResponse> getAllStrategies() {
        return strategyRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public StrategyResponse getStrategyById(Long id) {
        return strategyRepository.findById(id)
                .map(this::convertToResponse)
                .orElse(null);
    }

    @Override
    public StrategyResponse createStrategy(CreateStrategyRequest request) {
        Strategy strategy = Strategy.builder()
                .name(request.getName())
                .type(request.getType())
                .config(request.getConfig())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : 1)
                .deleted(0)
                .createdTime(LocalDateTime.now())
                .updatedTime(LocalDateTime.now())
                .build();

        strategy = strategyRepository.save(strategy);
        log.info("策略创建成功：{}", strategy.getName());

        strategyEngine.refresh();

        return convertToResponse(strategy);
    }

    @Override
    public StrategyResponse updateStrategy(UpdateStrategyRequest request) {
        Strategy strategy = strategyRepository.findById(request.getId()).orElse(null);
        if (strategy == null) {
            log.warn("策略不存在：{}", request.getId());
            return null;
        }

        if (request.getName() != null) {
            strategy.setName(request.getName());
        }
        if (request.getType() != null) {
            strategy.setType(request.getType());
        }
        if (request.getConfig() != null) {
            strategy.setConfig(request.getConfig());
        }
        if (request.getDescription() != null) {
            strategy.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            strategy.setStatus(request.getStatus());
        }
        strategy.setUpdatedTime(LocalDateTime.now());

        strategy = strategyRepository.save(strategy);
        log.info("策略更新成功：{}", strategy.getName());

        strategyEngine.refresh();

        return convertToResponse(strategy);
    }

    @Override
    public void deleteStrategy(Long id) {
        strategyRepository.deleteById(id);
        log.info("策略删除成功：{}", id);

        strategyEngine.refresh();
    }

    @Override
    public void enableStrategy(Long id) {
        strategyRepository.findById(id).ifPresent(strategy -> {
            strategy.setStatus(1);
            strategy.setUpdatedTime(LocalDateTime.now());
            strategyRepository.save(strategy);
            log.info("策略启用成功：{}", strategy.getName());

            strategyEngine.refresh();
        });
    }

    @Override
    public void disableStrategy(Long id) {
        strategyRepository.findById(id).ifPresent(strategy -> {
            strategy.setStatus(0);
            strategy.setUpdatedTime(LocalDateTime.now());
            strategyRepository.save(strategy);
            log.info("策略停用成功：{}", strategy.getName());

            strategyEngine.refresh();
        });
    }

    @Override
    public List<SignalResponse> screenStrategy(Long strategyId, int limit) {
        Strategy strategy = strategyRepository.findById(strategyId).orElse(null);
        if (strategy == null) {
            log.warn("策略不存在：{}", strategyId);
            return new ArrayList<>();
        }

        strategyEngine.refresh();

        Account account = Account.builder()
                .cash(BigDecimal.valueOf(1000000))
                .marketValue(BigDecimal.ZERO)
                .totalAsset(BigDecimal.valueOf(1000000))
                .profitLoss(BigDecimal.ZERO)
                .profitRate(BigDecimal.ZERO)
                .build();

        List<Signal> allSignals = new ArrayList<>();

        for (Map.Entry<String, String> entry : DEFAULT_STOCKS.entrySet()) {
            String code = entry.getKey();
            String name = entry.getValue();

            try {
                List<com.qianyu.market.entity.MarketData> historyData = marketService.getHistoryData(code, 60);
                if (historyData == null || historyData.isEmpty()) {
                    continue;
                }

                com.qianyu.market.entity.MarketData latestData = historyData.getLast();

                List<MarketData.KlineItem> klineItems = new ArrayList<>();
                for (com.qianyu.market.entity.MarketData data : historyData) {
                    klineItems.add(MarketData.KlineItem.builder()
                            .date(data.getTradeDate() != null ? data.getTradeDate().toString() : "")
                            .open(data.getOpenPrice())
                            .close(data.getClosePrice())
                            .high(data.getHighPrice())
                            .low(data.getLowPrice())
                            .volume(data.getVolume())
                            .amount(data.getAmount())
                            .build());
                }

                MarketData marketData = MarketData.builder()
                        .code(code)
                        .name(name)
                        .currentPrice(latestData.getClosePrice())
                        .openPrice(latestData.getOpenPrice())
                        .highPrice(latestData.getHighPrice())
                        .lowPrice(latestData.getLowPrice())
                        .closePrice(latestData.getClosePrice())
                        .volume(latestData.getVolume())
                        .amount(latestData.getAmount())
                        .change(latestData.getChange())
                        .changeRatio(latestData.getChangeRatio())
                        .historyKlines(klineItems)
                        .build();

                Signal signal = strategyEngine.executeStrategy(strategy.getType(), marketData, account);
                if (signal != null && !"HOLD".equals(signal.getAction())) {
                    allSignals.add(signal);
                }
            } catch (Exception e) {
                log.error("策略筛选股票异常：code={}, error={}", code, e.getMessage());
            }
        }

        allSignals.sort((a, b) -> {
            Integer strengthA = a.getStrength() != null ? a.getStrength() : 0;
            Integer strengthB = b.getStrength() != null ? b.getStrength() : 0;
            return strengthB.compareTo(strengthA);
        });

        List<SignalResponse> responses = new ArrayList<>();
        int rank = 1;
        for (Signal signal : allSignals) {
            if (rank > limit) {
                break;
            }
            responses.add(SignalResponse.builder()
                    .rank(rank++)
                    .code(signal.getCode())
                    .name(signal.getName())
                    .action(signal.getAction())
                    .ratio(signal.getRatio())
                    .reason(signal.getMessage())
                    .priceHint(signal.getRatio() != null ? signal.getRatio().multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO)
                    .score(signal.getStrength() != null ? BigDecimal.valueOf(signal.getStrength()) : BigDecimal.ZERO)
                    .build());
        }

        log.info("策略筛选完成：strategyId={}, 符合条件股票数={}", strategyId, responses.size());
        return responses;
    }

    private StrategyResponse convertToResponse(Strategy strategy) {
        return StrategyResponse.builder()
                .id(strategy.getId())
                .name(strategy.getName())
                .type(strategy.getType())
                .config(strategy.getConfig())
                .status(strategy.getStatus())
                .description(strategy.getDescription())
                .createdTime(strategy.getCreatedTime())
                .updatedTime(strategy.getUpdatedTime())
                .build();
    }

    @Override
    public StrategyResponse createStrategyFromAi(String strategyJson) {
        try {
            // 清理JSON字符串，移除可能的markdown代码块标记
            String cleanJson = strategyJson.trim();
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.substring(7);
            }
            if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.substring(3);
            }
            if (cleanJson.endsWith("```")) {
                cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
            }
            cleanJson = cleanJson.trim();

            // 解析JSON
            Map<String, Object> strategyMap = objectMapper.readValue(cleanJson, Map.class);

            CreateStrategyRequest request = new CreateStrategyRequest();
            request.setName((String) strategyMap.get("name"));
            request.setType((String) strategyMap.get("type"));
            request.setDescription((String) strategyMap.get("description"));

            // 将config对象转为JSON字符串
            Object configObj = strategyMap.get("config");
            if (configObj instanceof Map) {
                request.setConfig(objectMapper.writeValueAsString(configObj));
            } else {
                request.setConfig((String) configObj);
            }

            request.setStatus(1);

            return createStrategy(request);
        } catch (Exception e) {
            log.error("解析AI策略JSON失败：{}", strategyJson, e);
            throw new RuntimeException("AI策略格式解析失败：" + e.getMessage());
        }
    }
}