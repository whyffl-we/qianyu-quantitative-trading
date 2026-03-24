package com.qianyu.simulation.service;

import com.qianyu.simulation.entity.SimulationRecord;
import com.qianyu.simulation.entity.dto.SimulationRecordRequest;
import com.qianyu.simulation.entity.vo.SimulationRecordResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * 模拟交易服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface SimulationService {

    /**
     * 获取今日交易记录。
     */
    List<SimulationRecordResponse> getTodayRecords();

    /**
     * 根据日期获取交易记录。
     */
    List<SimulationRecordResponse> getRecordsByDate(LocalDate date);

    /**
     * 录入交易记录。
     */
    SimulationRecordResponse addRecord(SimulationRecordRequest request);

    /**
     * 更新交易记录。
     */
    SimulationRecordResponse updateRecord(Long id, SimulationRecordRequest request);

    /**
     * 删除交易记录。
     */
    void deleteRecord(Long id);

    /**
     * 获取账户ID。
     */
    Long getCurrentAccountId();
}