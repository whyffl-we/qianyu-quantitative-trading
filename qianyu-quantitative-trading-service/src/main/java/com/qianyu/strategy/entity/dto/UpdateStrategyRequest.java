package com.qianyu.strategy.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 更新策略请求DTO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStrategyRequest {

    /**
     * 策略ID。
     */
    @NotNull(message = "策略ID不能为空")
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
     * 策略描述。
     */
    private String description;

    /**
     * 状态：1-启用，0-停用。
     */
    @JsonProperty("status")
    private Integer status;
}