package com.qianyu.position.service;

import com.qianyu.position.entity.PositionSnapshot;

import java.time.LocalDate;
import java.util.List;

/**
 * 持仓快照服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface PositionSnapshotService {

    /**
     * 获取持仓快照列表。
     *
     * @param accountId 账户ID
     * @param date 日期
     * @return 持仓快照列表
     */
    List<PositionSnapshot> getSnapshots(Long accountId, LocalDate date);
}
