package com.qianyu.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * MiniMax AI配置。
 * <p>
 * 从环境变量读取MiniMax API配置。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Data
@Component
public class MiniMaxConfig {

    @Value("${minimax.token:}")
    private String token;

    public boolean isConfigured() {
        return token != null && !token.isBlank();
    }
}
