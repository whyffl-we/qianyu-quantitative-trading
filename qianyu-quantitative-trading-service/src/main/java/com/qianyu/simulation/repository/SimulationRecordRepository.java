package com.qianyu.simulation.repository;

import com.qianyu.simulation.entity.SimulationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 模拟交易记录JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface SimulationRecordRepository extends JpaRepository<SimulationRecord, Long> {

    /**
     * 根据交易日期查询记录。
     *
     * @param tradeDate 交易日期
     * @return 记录列表
     */
    List<SimulationRecord> findByTradeDateOrderByCreatedTimeDesc(LocalDate tradeDate);

    /**
     * 查询所有未删除的记录。
     *
     * @return 记录列表
     */
    List<SimulationRecord> findByDeletedOrderByCreatedTimeDesc(Integer deleted);

    /**
     * 根据账户ID查询交易记录。
     *
     * @param accountId 账户ID
     * @return 记录列表
     */
    List<SimulationRecord> findByAccountId(Long accountId);
}