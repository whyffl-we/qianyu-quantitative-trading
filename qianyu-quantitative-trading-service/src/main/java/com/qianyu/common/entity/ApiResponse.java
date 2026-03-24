package com.qianyu.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用响应包装类。
 * <p>
 * 所有Controller接口返回值统一使用此包装类。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * 响应码：0表示成功，-1表示失败。
     */
    private Integer code;

    /**
     * 响应信息。
     */
    private String msg;

    /**
     * 业务数据。
     */
    private T data;

    /**
     * 返回成功响应，无数据。
     *
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(0, "ok", null);
    }

    /**
     * 返回成功响应，带数据。
     *
     * @param data 业务数据
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "ok", data);
    }

    /**
     * 返回成功响应，带消息和数据。
     *
     * @param msg  响应消息
     * @param data 业务数据
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(String msg, T data) {
        return new ApiResponse<>(0, msg, data);
    }

    /**
     * 返回失败响应。
     *
     * @param msg 错误消息
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> failure(String msg) {
        return new ApiResponse<>(-1, msg, null);
    }

    /**
     * 返回失败响应，带错误码。
     *
     * @param code 错误码
     * @param msg  错误消息
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> failure(Integer code, String msg) {
        return new ApiResponse<>(code, msg, null);
    }
}