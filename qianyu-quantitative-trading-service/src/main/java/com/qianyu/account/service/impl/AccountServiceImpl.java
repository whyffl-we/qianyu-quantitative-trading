package com.qianyu.account.service.impl;

import com.qianyu.account.entity.Account;
import com.qianyu.account.entity.Position;
import com.qianyu.account.entity.vo.AccountHistoryResponse;
import com.qianyu.account.entity.vo.AccountResponse;
import com.qianyu.account.entity.vo.PositionResponse;
import com.qianyu.account.repository.AccountRepository;
import com.qianyu.account.repository.PositionRepository;
import com.qianyu.account.service.AccountService;
import com.qianyu.market.service.MarketService;
import com.qianyu.signal.entity.StockSignal;
import com.qianyu.signal.repository.StockSignalRepository;
import com.qianyu.simulation.entity.SimulationRecord;
import com.qianyu.simulation.repository.SimulationRecordRepository;
import com.qianyu.strategy.entity.Strategy;
import com.qianyu.strategy.repository.StrategyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 账户服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PositionRepository positionRepository;
    private final MarketService marketService;
    private final StrategyRepository strategyRepository;
    private final StockSignalRepository stockSignalRepository;
    private final SimulationRecordRepository simulationRecordRepository;

    public AccountServiceImpl(AccountRepository accountRepository,
                              PositionRepository positionRepository,
                              MarketService marketService,
                              StrategyRepository strategyRepository,
                              StockSignalRepository stockSignalRepository,
                              SimulationRecordRepository simulationRecordRepository) {
        this.accountRepository = accountRepository;
        this.positionRepository = positionRepository;
        this.marketService = marketService;
        this.strategyRepository = strategyRepository;
        this.stockSignalRepository = stockSignalRepository;
        this.simulationRecordRepository = simulationRecordRepository;
    }

    @Override
    public AccountResponse getAccount(Long accountId) {
        Account account;
        if (accountId != null) {
            account = accountRepository.findById(accountId).orElse(null);
        } else {
            account = accountRepository.findLatestAccount(PageRequest.of(0, 1)).stream().findFirst().orElse(null);
        }

        if (account == null) {
            account = Account.builder()
                    .date(LocalDate.now())
                    .cash(new BigDecimal("1000000"))
                    .totalAsset(new BigDecimal("1000000"))
                    .marketValue(BigDecimal.ZERO)
                    .profitLoss(BigDecimal.ZERO)
                    .profitRate(BigDecimal.ZERO)
                    .deleted(0)
                    .build();
            account = accountRepository.save(account);
        }

        return convertToResponse(account);
    }

    @Override
    public List<AccountResponse> getAccountList() {
        return accountRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountResponse createAccount(String name, BigDecimal initialCash) {
        Account account = Account.builder()
                .name(name)
                .date(LocalDate.now())
                .cash(initialCash)
                .totalAsset(initialCash)
                .marketValue(BigDecimal.ZERO)
                .profitLoss(BigDecimal.ZERO)
                .profitRate(BigDecimal.ZERO)
                .deleted(0)
                .createdTime(LocalDateTime.now())
                .updatedTime(LocalDateTime.now())
                .build();
        account = accountRepository.save(account);
        log.info("创建新账户：id={}, name={}, initialCash={}", account.getId(), name, initialCash);
        return convertToResponse(account);
    }

    @Override
    public List<PositionResponse> getPositions(Long accountId) {
        List<Position> positions;
        if (accountId != null) {
            positions = positionRepository.findByAccountId(accountId);
        } else {
            positions = positionRepository.findAll();
        }
        return positions.stream()
                .map(this::convertToPositionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void refreshAccount(Long accountId) {
        List<Position> positions;
        if (accountId != null) {
            positions = positionRepository.findByAccountId(accountId);
        } else {
            positions = positionRepository.findAll();
        }

        BigDecimal totalMarketValue = BigDecimal.ZERO;

        for (Position position : positions) {
            try {
                var quote = marketService.getRealtimeQuote(position.getCode());
                if (quote != null) {
                    BigDecimal marketValue = quote.getCurrentPrice()
                            .multiply(BigDecimal.valueOf(position.getVolume()));
                    totalMarketValue = totalMarketValue.add(marketValue);
                }
            } catch (Exception e) {
                log.error("获取股票行情失败：code={}", position.getCode(), e);
            }
        }

        Account account;
        if (accountId != null) {
            account = accountRepository.findById(accountId).orElse(null);
        } else {
            account = accountRepository.findLatestAccount(PageRequest.of(0, 1)).stream().findFirst().orElse(null);
        }

        if (account != null) {
            account.setMarketValue(totalMarketValue);
            account.setTotalAsset(account.getCash().add(totalMarketValue));
            account.setUpdatedTime(LocalDateTime.now());
            accountRepository.save(account);
        }

        log.info("账户数据刷新完成");
    }

    @Override
    @Transactional
    public void deleteAccount(Long accountId) {
        log.info("开始删除账户及其关联数据：accountId={}", accountId);

        // 1. 删除该账户的持仓
        List<Position> positions = positionRepository.findByAccountId(accountId);
        positionRepository.deleteAll(positions);
        log.info("删除持仓记录：{}条", positions.size());

        // 2. 删除该账户的交易记录
        List<SimulationRecord> records = simulationRecordRepository.findByAccountId(accountId);
        simulationRecordRepository.deleteAll(records);
        log.info("删除交易记录：{}条", records.size());

        // 3. 删除该账户的策略
        List<Strategy> strategies = strategyRepository.findByAccountId(accountId);
        strategyRepository.deleteAll(strategies);
        log.info("删除策略：{}条", strategies.size());

        // 4. 删除该账户的信号
        List<StockSignal> signals = stockSignalRepository.findByAccountId(accountId);
        stockSignalRepository.deleteAll(signals);
        log.info("删除信号：{}条", signals.size());

        // 5. 删除账户
        accountRepository.deleteById(accountId);
        log.info("账户删除成功：accountId={}", accountId);
    }

    @Override
    public List<AccountHistoryResponse> getAccountHistory(Long accountId) {
        List<Account> accounts;
        if (accountId != null) {
            accounts = accountRepository.findById(accountId)
                    .map(List::of)
                    .orElse(List.of());
        } else {
            accounts = accountRepository.findLatestAccount(PageRequest.of(0, 100));
        }

        return accounts.stream()
                .map(account -> AccountHistoryResponse.builder()
                        .date(account.getDate().toString())
                        .totalAsset(account.getTotalAsset())
                        .profitLoss(account.getProfitLoss())
                        .profitRate(account.getProfitRate())
                        .build())
                .collect(Collectors.toList());
    }

    private AccountResponse convertToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .date(account.getDate())
                .cash(account.getCash())
                .totalAsset(account.getTotalAsset())
                .marketValue(account.getMarketValue())
                .profitLoss(account.getProfitLoss())
                .profitRate(account.getProfitRate())
                .build();
    }

    private PositionResponse convertToPositionResponse(Position position) {
        BigDecimal currentPrice = position.getCostPrice();
        BigDecimal marketValue = position.getCostAmount();
        BigDecimal profitLoss = BigDecimal.ZERO;
        BigDecimal profitLossRatio = BigDecimal.ZERO;

        try {
            var quote = marketService.getRealtimeQuote(position.getCode());
            if (quote != null && quote.getCurrentPrice() != null) {
                currentPrice = quote.getCurrentPrice();
                marketValue = currentPrice.multiply(BigDecimal.valueOf(position.getVolume()));
                profitLoss = marketValue.subtract(position.getCostAmount());
                if (position.getCostAmount().compareTo(BigDecimal.ZERO) > 0) {
                    profitLossRatio = profitLoss.divide(position.getCostAmount(), 4, BigDecimal.ROUND_HALF_UP);
                }
            }
        } catch (Exception e) {
            log.warn("获取股票行情失败：code={}", position.getCode());
        }

        return PositionResponse.builder()
                .id(position.getId())
                .accountId(position.getAccountId())
                .code(position.getCode())
                .name(position.getName())
                .volume(position.getVolume())
                .costPrice(position.getCostPrice())
                .costAmount(position.getCostAmount())
                .currentPrice(currentPrice)
                .marketValue(marketValue)
                .profitLoss(profitLoss)
                .profitLossRatio(profitLossRatio)
                .build();
    }
}