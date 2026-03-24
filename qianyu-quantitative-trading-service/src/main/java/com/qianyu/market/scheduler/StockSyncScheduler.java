package com.qianyu.market.scheduler;

import com.qianyu.market.repository.StockRepository;
import com.qianyu.market.service.StockSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 股票列表同步调度器。
 * <p>
 * 功能：
 * 1. 应用启动时同步一次（仅当今天未同步时）
 * 2. 每天0点同步一次
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Slf4j
@Component
public class StockSyncScheduler implements ApplicationRunner {

    private final StockSyncService stockSyncService;
    private final StockRepository stockRepository;

    public StockSyncScheduler(StockSyncService stockSyncService, StockRepository stockRepository) {
        this.stockSyncService = stockSyncService;
        this.stockRepository = stockRepository;
    }

    /**
     * 应用启动时执行一次同步（仅当今天未同步时）。
     */
    @Override
    public void run(ApplicationArguments args) {
        if (hasSyncedToday()) {
            log.info("今日已同步股票列表，跳过启动同步");
            return;
        }
        log.info("应用启动，开始同步股票列表...");
        stockSyncService.syncStockList();
    }

    /**
     * 检查今天是否已同步。
     */
    private boolean hasSyncedToday() {
        LocalDate today = LocalDate.now();
        return stockRepository.findFirstByLastSyncTime(today).isPresent();
    }

    /**
     * 每天凌晨0点执行同步。
     * <p>
     * cron表达式: 秒 分 时 日 月 周(可选)
     * 0 0 0 * * ? = 每天0点0分0秒
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void dailySync() {
        log.info("定时任务触发，开始同步股票列表...");
        stockSyncService.syncStockList();
    }
}