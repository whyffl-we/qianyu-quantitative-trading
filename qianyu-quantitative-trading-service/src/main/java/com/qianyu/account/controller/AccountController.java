package com.qianyu.account.controller;

import com.qianyu.account.entity.vo.AccountHistoryResponse;
import com.qianyu.account.entity.vo.AccountResponse;
import com.qianyu.account.entity.vo.PositionResponse;
import com.qianyu.account.service.AccountService;
import com.qianyu.common.entity.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户控制器。
 * <p>
 * 提供账户和持仓查询API。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * 获取账户信息。
     *
     * @param accountId 账户ID（可选）
     * @return 账户信息
     */
    @GetMapping
    public ApiResponse<AccountResponse> getAccount(@RequestParam(required = false) Long accountId) {
        log.info("获取账户信息，accountId={}", accountId);
        AccountResponse account = accountService.getAccount(accountId);
        return ApiResponse.success(account);
    }

    /**
     * 获取账户列表。
     *
     * @return 账户列表
     */
    @GetMapping("/list")
    public ApiResponse<List<AccountResponse>> getAccountList() {
        log.info("获取账户列表");
        List<AccountResponse> accounts = accountService.getAccountList();
        return ApiResponse.success(accounts);
    }

    /**
     * 创建账户。
     *
     * @param name 账户名称
     * @param initialCash 初始资金
     * @return 账户信息
     */
    @PostMapping("/create")
    public ApiResponse<AccountResponse> createAccount(
            @RequestParam String name,
            @RequestParam("initialCash") BigDecimal initialCash) {
        log.info("创建账户：name={}, initialCash={}", name, initialCash);
        AccountResponse account = accountService.createAccount(name, initialCash);
        return ApiResponse.success("账户创建成功", account);
    }

    /**
     * 获取持仓列表。
     *
     * @param accountId 账户ID（可选）
     * @return 持仓列表
     */
    @GetMapping("/positions")
    public ApiResponse<List<PositionResponse>> getPositions(@RequestParam(required = false) Long accountId) {
        log.info("获取持仓列表，accountId={}", accountId);
        List<PositionResponse> positions = accountService.getPositions(accountId);
        return ApiResponse.success(positions);
    }

    /**
     * 刷新账户数据。
     *
     * @param accountId 账户ID
     * @return 刷新结果
     */
    @PostMapping("/refresh")
    public ApiResponse<Void> refreshAccount(@RequestParam("accountId") Long accountId) {
        log.info("刷新账户数据，accountId={}", accountId);
        accountService.refreshAccount(accountId);
        return ApiResponse.success("账户数据刷新成功", null);
    }

    /**
     * 获取账户历史盈亏曲线。
     *
     * @param accountId 账户ID（可选）
     * @return 历史盈亏列表
     */
    @GetMapping("/history")
    public ApiResponse<List<AccountHistoryResponse>> getAccountHistory(@RequestParam(required = false) Long accountId) {
        log.info("获取账户历史盈亏曲线，accountId={}", accountId);
        List<AccountHistoryResponse> history = accountService.getAccountHistory(accountId);
        return ApiResponse.success(history);
    }

    /**
     * 删除账户。
     *
     * @param accountId 账户ID
     * @return 删除结果
     */
    @DeleteMapping("/{accountId}")
    public ApiResponse<Void> deleteAccount(@PathVariable Long accountId) {
        log.info("删除账户，accountId={}", accountId);
        accountService.deleteAccount(accountId);
        return ApiResponse.success("账户删除成功", null);
    }
}