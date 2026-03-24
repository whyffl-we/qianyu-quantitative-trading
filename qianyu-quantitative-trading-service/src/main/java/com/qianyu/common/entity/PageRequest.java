package com.qianyu.common.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页请求类。
 * <p>
 * 用于接收前端分页查询参数。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageRequest {

    /**
     * 当前页数，从1开始。
     */
    @JsonProperty("current_page")
    private Integer currentPage;

    /**
     * 每页条数。
     */
    @JsonProperty("page_size")
    private Integer pageSize;

    /**
     * 搜索关键字。
     */
    @JsonProperty("search")
    private String search;

    /**
     * 获取当前页数，默认1。
     *
     * @return 当前页数
     */
    public Integer getCurrentPage() {
        return currentPage != null && currentPage > 0 ? currentPage : 1;
    }

    /**
     * 获取每页条数，默认10。
     *
     * @return 每页条数
     */
    public Integer getPageSize() {
        return pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}