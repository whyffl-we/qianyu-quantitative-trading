package com.qianyu.signal.controller;

import com.qianyu.common.entity.ApiResponse;
import com.qianyu.signal.entity.vo.SignalResponse;
import com.qianyu.signal.service.SignalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 信号控制器。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@RestController
@RequestMapping("/api/signal")
public class SignalController {

    private final SignalService signalService;

    public SignalController(SignalService signalService) {
        this.signalService = signalService;
    }

    /**
     * 获取今日信号。
     */
    @GetMapping
    public ApiResponse<List<SignalResponse>> getTodaySignals() {
        log.info("获取今日信号");
        List<SignalResponse> signals = signalService.getTodaySignals();
        return ApiResponse.success(signals);
    }

    /**
     * 获取指定日期信号。
     */
    @GetMapping("/{date}")
    public ApiResponse<List<SignalResponse>> getSignalsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("获取信号：date={}", date);
        List<SignalResponse> signals = signalService.getSignalsByDate(date);
        return ApiResponse.success(signals);
    }
}