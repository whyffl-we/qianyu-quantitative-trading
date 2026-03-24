package com.qianyu.position.controller;

import com.qianyu.common.entity.ApiResponse;
import com.qianyu.position.entity.PositionSnapshot;
import com.qianyu.position.service.PositionSnapshotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 持仓控制器。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/position")
public class PositionController {

    private final PositionSnapshotService positionSnapshotService;

    public PositionController(PositionSnapshotService positionSnapshotService) {
        this.positionSnapshotService = positionSnapshotService;
    }

    /**
     * 获取持仓快照列表。
     *
     * @param accountId 账户ID
     * @param date 日期
     * @return 持仓快照列表
     */
    @GetMapping("/snapshots")
    public ApiResponse<List<PositionSnapshot>> getSnapshots(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("获取持仓快照：accountId={}, date={}", accountId, date);
        List<PositionSnapshot> snapshots = positionSnapshotService.getSnapshots(accountId, date);
        return ApiResponse.success(snapshots);
    }
}
