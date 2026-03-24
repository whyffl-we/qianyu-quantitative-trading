package com.qianyu.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate配置类。
 * <p>
 * 用于发起HTTP请求，调用外部接口。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
