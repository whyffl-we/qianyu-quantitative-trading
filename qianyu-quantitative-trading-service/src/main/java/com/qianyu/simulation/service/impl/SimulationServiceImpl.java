package com.qianyu.simulation.service.impl;

import com.qianyu.account.entity.Account;
import com.qianyu.account.entity.Position;
import com.qianyu.account.repository.AccountRepository;
import com.qianyu.account.repository.PositionRepository;
import com.qianyu.simulation.entity.SimulationRecord;
import com.qianyu.simulation.entity.dto.SimulationRecordRequest;
import com.qianyu.simulation.entity.vo.SimulationRecordResponse;
import com.qianyu.simulation.repository.SimulationRecordRepository;
import com.qianyu.simulation.service.SimulationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 模拟交易服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class SimulationServiceImpl implements SimulationService {

    private final SimulationRecordRepository simulationRecordRepository;
    private final AccountRepository accountRepository;
    private final PositionRepository positionRepository;

    private static final Long DEFAULT_ACCOUNT_ID = 1L;

    public SimulationServiceImpl(SimulationRecordRepository simulationRecordRepository,
                                AccountRepository accountRepository,
                                PositionRepository positionRepository) {
        this.simulationRecordRepository = simulationRecordRepository;
        this.accountRepository = accountRepository;
        this.positionRepository = positionRepository;
    }

    @Override
    public List<SimulationRecordResponse> getTodayRecords() {
        // 返回所有未删除的记录，不限制日期
        return simulationRecordRepository.findByDeletedOrderByCreatedTimeDesc(0).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<SimulationRecordResponse> getRecordsByDate(LocalDate date) {
        return simulationRecordRepository.findByTradeDateOrderByCreatedTimeDesc(date).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SimulationRecordResponse addRecord(SimulationRecordRequest request) {
        // 使用请求中的accountId，如果没有则使用默认账户ID 1
        Long accountId = request.getAccountId() != null ? request.getAccountId() : DEFAULT_ACCOUNT_ID;

        SimulationRecord record = SimulationRecord.builder()
                .accountId(accountId)
                .tradeDate(request.getTradeDate() != null ? LocalDate.parse(request.getTradeDate()) : LocalDate.now())
                .code(request.getCode())
                .name(request.getName() != null ? request.getName() : request.getCode())
                .direction(request.getDirection())
                .price(request.getPrice())
                .volume(request.getVolume())
                .amount(request.getPrice().multiply(BigDecimal.valueOf(request.getVolume())))
                .remark(request.getRemark())
                .deleted(0)
                .createdTime(LocalDateTime.now())
                .build();

        processTrade(record);
        record = simulationRecordRepository.save(record);
        log.info("模拟交易记录添加成功：{}", record);

        return convertToResponse(record);
    }

    @Override
    @Transactional
    public SimulationRecordResponse updateRecord(Long id, SimulationRecordRequest request) {
        SimulationRecord record = simulationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        record.setTradeDate(request.getTradeDate() != null ? LocalDate.parse(request.getTradeDate()) : record.getTradeDate());
        record.setCode(request.getCode());
        record.setName(request.getName());
        record.setDirection(request.getDirection());
        record.setPrice(request.getPrice());
        record.setVolume(request.getVolume());
        record.setAmount(request.getPrice().multiply(BigDecimal.valueOf(request.getVolume())));
        record.setRemark(request.getRemark());

        return convertToResponse(simulationRecordRepository.save(record));
    }

    @Override
    @Transactional
    public void deleteRecord(Long id) {
        simulationRecordRepository.deleteById(id);
        log.info("模拟交易记录删除成功：id={}", id);
    }

    @Override
    public Long getCurrentAccountId() {
        return DEFAULT_ACCOUNT_ID;
    }

    private void processTrade(SimulationRecord record) {
        Long accountId = record.getAccountId();
        String code = record.getCode();
        String direction = record.getDirection();
        BigDecimal price = record.getPrice();
        Integer volume = record.getVolume();
        BigDecimal amount = record.getAmount();

        log.info("处理交易：direction={}, code={}, amount={}, accountId={}", direction, code, amount, accountId);

        // 直接获取账户，不创建新账户
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账户不存在，accountId=" + accountId));

        // 检查可用资金
        if ("BUY".equals(direction)) {
            if (account.getCash().compareTo(amount) < 0) {
                throw new RuntimeException("可用资金不足！当前可用：" + account.getCash() + "，需要：" + amount);
            }
        }

        Position position = positionRepository.findByAccountId(accountId).stream()
                .filter(p -> p.getCode().equals(code))
                .findFirst()
                .orElse(null);

        if ("BUY".equals(direction)) {
            if (position == null) {
                position = Position.builder()
                        .accountId(accountId)
                        .code(code)
                        .name(record.getName())
                        .volume(volume)
                        .costPrice(price)
                        .costAmount(amount)
                        .deleted(0)
                        .updatedTime(LocalDateTime.now())
                        .build();
                positionRepository.save(position);
                log.info("创建新持仓：code={}, volume={}", code, volume);
            } else {
                BigDecimal totalCost = position.getCostAmount().add(amount);
                Integer totalVolume = position.getVolume() + volume;
                BigDecimal newCostPrice = totalCost.divide(BigDecimal.valueOf(totalVolume), 4, RoundingMode.HALF_UP);
                position.setVolume(totalVolume);
                position.setCostPrice(newCostPrice);
                position.setCostAmount(totalCost);
                position.setUpdatedTime(LocalDateTime.now());
                positionRepository.save(position);
                log.info("更新持仓：code={}, volume={}", code, totalVolume);
            }

            log.info("买入前账户资金：id={}, cash={}", account.getId(), account.getCash());
            account.setCash(account.getCash().subtract(amount));
            accountRepository.save(account);
            log.info("买入后账户资金：id={}, cash={}", account.getId(), account.getCash());

        } else if ("SELL".equals(direction)) {
            if (position == null || position.getVolume() < volume) {
                throw new RuntimeException("持仓数量不足");
            }

            BigDecimal realizedProfit = price.subtract(position.getCostPrice())
                    .multiply(BigDecimal.valueOf(volume));

            Integer remainingVolume = position.getVolume() - volume;
            if (remainingVolume == 0) {
                positionRepository.delete(position);
            } else {
                position.setVolume(remainingVolume);
                position.setCostAmount(position.getCostPrice().multiply(BigDecimal.valueOf(remainingVolume)));
                position.setUpdatedTime(LocalDateTime.now());
                positionRepository.save(position);
            }

            log.info("卖出前账户资金：id={}, cash={}", account.getId(), account.getCash());
            account.setCash(account.getCash().add(amount));
            record.setRealizedProfit(realizedProfit);
            accountRepository.save(account);
            log.info("卖出后账户资金：id={}, cash={}", account.getId(), account.getCash());
        }
    }

    private SimulationRecordResponse convertToResponse(SimulationRecord record) {
        return SimulationRecordResponse.builder()
                .id(record.getId())
                .accountId(record.getAccountId())
                .tradeDate(record.getTradeDate() != null ? record.getTradeDate().toString() : null)
                .code(record.getCode())
                .name(record.getName())
                .direction(record.getDirection())
                .price(record.getPrice())
                .volume(record.getVolume())
                .amount(record.getAmount())
                .realizedProfit(record.getRealizedProfit())
                .remark(record.getRemark())
                .build();
    }
}