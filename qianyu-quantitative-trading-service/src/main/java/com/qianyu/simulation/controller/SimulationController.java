package com.qianyu.simulation.controller;

import com.qianyu.common.entity.ApiResponse;
import com.qianyu.simulation.entity.dto.SimulationRecordRequest;
import com.qianyu.simulation.entity.vo.SimulationRecordResponse;
import com.qianyu.simulation.service.SimulationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模拟交易控制器。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    /**
     * 获取今日交易记录。
     */
    @GetMapping("/today")
    public ApiResponse<List<SimulationRecordResponse>> getTodayRecords() {
        log.info("获取今日交易记录");
        List<SimulationRecordResponse> records = simulationService.getTodayRecords();
        return ApiResponse.success(records);
    }

    /**
     * 录入交易记录。
     */
    @PostMapping("/record")
    public ApiResponse<SimulationRecordResponse> addRecord(@Valid @RequestBody SimulationRecordRequest request) {
        log.info("录入交易记录：{} {} {}股 @ {}",
                request.getDirection(), request.getCode(), request.getVolume(), request.getPrice());
        SimulationRecordResponse response = simulationService.addRecord(request);
        return ApiResponse.success("录入成功", response);
    }

    /**
     * 更新交易记录。
     */
    @PutMapping("/record/{id}")
    public ApiResponse<SimulationRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody SimulationRecordRequest request) {
        log.info("更新交易记录：id={}", id);
        SimulationRecordResponse response = simulationService.updateRecord(id, request);
        return ApiResponse.success("更新成功", response);
    }

    /**
     * 删除交易记录。
     */
    @DeleteMapping("/record/{id}")
    public ApiResponse<Void> deleteRecord(@PathVariable Long id) {
        log.info("删除交易记录：id={}", id);
        simulationService.deleteRecord(id);
        return ApiResponse.success("删除成功", null);
    }
}