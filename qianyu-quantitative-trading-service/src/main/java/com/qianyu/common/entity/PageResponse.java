package com.qianyu.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页响应类。
 * <p>
 * 用于返回分页查询结果。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    /**
     * 总条数。
     */
    private Integer total;

    /**
     * 当前页数。
     */
    private Integer currentPage;

    /**
     * 每页条数。
     */
    private Integer pageSize;

    /**
     * 数据列表。
     */
    private List<T> data;

    /**
     * 构建分页响应。
     *
     * @param total       总条数
     * @param currentPage 当前页数
     * @param pageSize    每页条数
     * @param data        数据列表
     * @return PageResponse
     */
    public static <T> PageResponse<T> of(Integer total, Integer currentPage, Integer pageSize, List<T> data) {
        return new PageResponse<>(total, currentPage, pageSize, data);
    }
}