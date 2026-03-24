package com.qianyu.account.repository;

import com.qianyu.account.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 账户JPA仓库接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * 查询指定日期的最新账户。
     *
     * @param date 日期
     * @return 账户
     */
    Optional<Account> findTopByDateOrderByIdDesc(LocalDate date);

    /**
     * 查询指定ID和日期的最新账户。
     *
     * @param id   账户ID
     * @param date 日期
     * @return 账户
     */
    Optional<Account> findTopByIdAndDateOrderByIdDesc(Long id, LocalDate date);

    /**
     * 查询最新账户。
     *
     * @param pageable 分页参数
     * @return 账户分页结果
     */
    Page<Account> findAll(Pageable pageable);

    /**
     * 查询最新账户。
     *
     * @return 账户
     */
    @Query("SELECT a FROM Account a ORDER BY a.id DESC")
    List<Account> findLatestAccount(Pageable pageable);
}
