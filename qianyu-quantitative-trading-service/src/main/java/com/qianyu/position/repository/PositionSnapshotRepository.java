package com.qianyu.position.repository;

import com.qianyu.position.entity.PositionSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 持仓快照JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface PositionSnapshotRepository extends JpaRepository<PositionSnapshot, Long> {

    /**
     * 根据账户ID和日期查询快照。
     *
     * @param accountId 账户ID
     * @param snapshotDate 快照日期
     * @return 快照列表
     */
    List<PositionSnapshot> findByAccountIdAndSnapshotDate(Long accountId, LocalDate snapshotDate);
}