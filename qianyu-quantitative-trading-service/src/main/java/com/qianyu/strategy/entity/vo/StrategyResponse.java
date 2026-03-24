package com.qianyu.strategy.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 策略响应VO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StrategyResponse {

    /**
     * 策略ID。
     */
    private Long id;

    /**
     * 策略名称。
     */
    private String name;

    /**
     * 策略类型。
     */
    private String type;

    /**
     * 策略配置JSON。
     */
    private String config;

    /**
     * 状态：1-启用，0-停用。
     */
    private Integer status;

    /**
     * 策略描述。
     */
    private String description;

    /**
     * 创建时间。
     */
    @JsonProperty("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间。
     */
    @JsonProperty("updated_time")
    private LocalDateTime updatedTime;
}