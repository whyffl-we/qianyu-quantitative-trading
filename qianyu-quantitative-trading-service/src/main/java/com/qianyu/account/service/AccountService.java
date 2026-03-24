package com.qianyu.account.service;

import com.qianyu.account.entity.vo.AccountHistoryResponse;
import com.qianyu.account.entity.vo.AccountResponse;
import com.qianyu.account.entity.vo.PositionResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface AccountService {

    /**
     * 获取账户信息。
     *
     * @param accountId 账户ID，如果为null则获取当前账户
     * @return 账户信息
     */
    AccountResponse getAccount(Long accountId);

    /**
     * 获取账户列表。
     *
     * @return 账户列表
     */
    List<AccountResponse> getAccountList();

    /**
     * 创建账户。
     *
     * @param name 账户名称
     * @param initialCash 初始资金
     * @return 账户信息
     */
    AccountResponse createAccount(String name, BigDecimal initialCash);

    /**
     * 获取持仓列表。
     *
     * @param accountId 账户ID，如果为null则获取当前账户持仓
     * @return 持仓列表
     */
    List<PositionResponse> getPositions(Long accountId);

    /**
     * 刷新账户数据。
     *
     * @param accountId 账户ID
     */
    void refreshAccount(Long accountId);

    /**
     * 删除账户。
     *
     * @param accountId 账户ID
     */
    void deleteAccount(Long accountId);

    /**
     * 获取账户历史盈亏曲线数据。
     *
     * @param accountId 账户ID
     * @return 历史盈亏列表
     */
    List<AccountHistoryResponse> getAccountHistory(Long accountId);
}