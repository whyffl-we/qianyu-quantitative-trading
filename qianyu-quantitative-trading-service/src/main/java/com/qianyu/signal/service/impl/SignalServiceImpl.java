package com.qianyu.signal.service.impl;

import com.qianyu.signal.entity.StockSignal;
import com.qianyu.signal.entity.vo.SignalResponse;
import com.qianyu.signal.repository.StockSignalRepository;
import com.qianyu.signal.service.SignalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 信号服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class SignalServiceImpl implements SignalService {

    private final StockSignalRepository stockSignalRepository;

    public SignalServiceImpl(StockSignalRepository stockSignalRepository) {
        this.stockSignalRepository = stockSignalRepository;
    }

    @Override
    public List<SignalResponse> getTodaySignals() {
        return getSignalsByDate(LocalDate.now());
    }

    @Override
    public List<SignalResponse> getSignalsByDate(LocalDate date) {
        List<StockSignal> signals = stockSignalRepository.findBySignalDate(date);
        return convertToResponse(signals);
    }

    private List<SignalResponse> convertToResponse(List<StockSignal> signals) {
        int[] rank = {1};
        return signals.stream()
                .map(signal -> SignalResponse.builder()
                        .rank(rank[0]++)
                        .code(signal.getCode())
                        .name(signal.getName())
                        .action(signal.getAction())
                        .ratio(signal.getRatio())
                        .reason(signal.getReason())
                        .priceHint(signal.getPriceHint())
                        .score(signal.getScore())
                        .build())
                .collect(Collectors.toList());
    }
}