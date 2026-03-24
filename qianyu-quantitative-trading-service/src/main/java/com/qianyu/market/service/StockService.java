package com.qianyu.market.service;

import com.qianyu.market.entity.Stock;

import java.util.List;

/**
 * 股票服务接口。
 *
 * @author qianyu
 * @date 2026/3/19
 */
public interface StockService {

    /**
     * 获取所有股票。
     *
     * @return 股票列表
     */
    List<Stock> getAllStocks();

    /**
     * 根据代码或名称模糊搜索。
     *
     * @param keyword 关键词
     * @return 股票列表
     */
    List<Stock> searchStocks(String keyword);
}
