package com.qianyu.strategy.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建策略请求DTO。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateStrategyRequest {

    /**
     * 策略名称。
     */
    @NotBlank(message = "策略名称不能为空")
    private String name;

    /**
     * 策略类型。
     */
    @NotBlank(message = "策略类型不能为空")
    private String type;

    /**
     * 策略配置JSON。
     */
    @NotBlank(message = "策略配置不能为空")
    private String config;

    /**
     * 策略描述。
     */
    private String description;

    /**
     * 状态：1-启用，0-停用。
     */
    @JsonProperty("status")
    @NotNull(message = "状态不能为空")
    private Integer status;
}