package com.qianyu.signal.service;

import com.qianyu.signal.entity.vo.SignalResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * 信号服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface SignalService {

    /**
     * 获取今日信号。
     */
    List<SignalResponse> getTodaySignals();

    /**
     * 获取指定日期信号。
     */
    List<SignalResponse> getSignalsByDate(LocalDate date);
}