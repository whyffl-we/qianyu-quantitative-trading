package com.qianyu.signal.repository;

import com.qianyu.signal.entity.StockSignal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 股票信号JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface StockSignalRepository extends JpaRepository<StockSignal, Long> {

    /**
     * 根据日期查询信号。
     *
     * @param signalDate 信号日期
     * @return 信号列表
     */
    List<StockSignal> findBySignalDate(LocalDate signalDate);

    /**
     * 根据策略ID和日期查询信号。
     *
     * @param strategyId 策略ID
     * @param signalDate 信号日期
     * @return 信号列表
     */
    List<StockSignal> findByStrategyIdAndSignalDate(Long strategyId, LocalDate signalDate);

    /**
     * 根据账户ID查询信号。
     *
     * @param accountId 账户ID
     * @return 信号列表
     */
    List<StockSignal> findByAccountId(Long accountId);
}