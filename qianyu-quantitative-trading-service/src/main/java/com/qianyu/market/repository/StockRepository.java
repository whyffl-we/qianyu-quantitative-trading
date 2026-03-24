package com.qianyu.market.repository;

import com.qianyu.market.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 股票JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    /**
     * 根据代码模糊搜索。
     *
     * @param code 代码
     * @return 股票列表
     */
    @Query("SELECT s FROM Stock s WHERE s.code LIKE %:code%")
    List<Stock> findByCodeContaining(@Param("code") String code);

    /**
     * 根据名称模糊搜索。
     *
     * @param name 名称
     * @return 股票列表
     */
    @Query("SELECT s FROM Stock s WHERE s.name LIKE %:name%")
    List<Stock> findByNameContaining(@Param("name") String name);

    /**
     * 根据代码或名称模糊搜索。
     *
     * @param keyword 关键词
     * @return 股票列表
     */
    @Query("SELECT s FROM Stock s WHERE s.code LIKE %:keyword% OR s.name LIKE %:keyword%")
    List<Stock> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 根据最后同步时间查询一只股票。
     *
     * @param lastSyncTime 最后同步时间
     * @return 股票（如果存在）
     */
    Optional<Stock> findFirstByLastSyncTime(LocalDate lastSyncTime);
}
