package com.qianyu.strategy.repository;

import com.qianyu.strategy.entity.Strategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 策略JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface StrategyRepository extends JpaRepository<Strategy, Long>, JpaSpecificationExecutor<Strategy> {

    /**
     * 查询所有策略。
     *
     * @return 策略列表
     */
    List<Strategy> findAll();

    /**
     * 分页查询策略。
     *
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<Strategy> findAll(Pageable pageable);

    /**
     * 根据状态查询策略。
     *
     * @param status 状态
     * @return 策略列表
     */
    List<Strategy> findByStatus(Integer status);

    /**
     * 根据账户ID查询策略。
     *
     * @param accountId 账户ID
     * @return 策略列表
     */
    List<Strategy> findByAccountId(Long accountId);
}