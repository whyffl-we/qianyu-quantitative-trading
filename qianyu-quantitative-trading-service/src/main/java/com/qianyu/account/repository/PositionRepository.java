package com.qianyu.account.repository;

import com.qianyu.account.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 持仓JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {

    /**
     * 根据账户ID查询持仓列表。
     *
     * @param accountId 账户ID
     * @return 持仓列表
     */
    List<Position> findByAccountId(Long accountId);
}