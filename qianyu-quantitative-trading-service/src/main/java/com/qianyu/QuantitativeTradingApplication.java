package com.qianyu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * A股量化交易系统启动类。
 * <p>
 * 提供完整的量化交易系统后端服务，包括行情、策略、交易、风控等功能。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@SpringBootApplication
@EnableScheduling
public class QuantitativeTradingApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuantitativeTradingApplication.class, args);
    }
}