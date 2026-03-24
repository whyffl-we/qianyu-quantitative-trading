package com.qianyu.market.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.market.entity.Stock;
import com.qianyu.market.repository.StockRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 股票列表同步服务。
 * <p>
 * 从新浪财经接口获取A股股票列表，同步到本地数据库。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Slf4j
@Service
public class StockSyncService {

    private final StockRepository stockRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public StockSyncService(StockRepository stockRepository, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.stockRepository = stockRepository;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 从新浪财经同步所有A股股票列表。
     */
    @Transactional
    public void syncStockList() {
        log.info("开始同步A股股票列表...");
        long startTime = System.currentTimeMillis();

        try {
            List<Stock> allStocks = new ArrayList<>();

            // 新浪财经A股列表接口 - 分页获取
            String baseUrl = "https://vip.stock.finance.sina.com.cn/quotes_service/api/json_v2.php/Market_Center.getHQNodeDataSimple?page={page}&num=5000&sort=symbol&asc=1&node=hs_a";

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            headers.set("Referer", "https://finance.sina.com.cn/");
            headers.set("Accept", "application/json, text/plain, */*");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            // 循环获取所有页，直到没有数据
            int page = 1;
            int totalCount = 0;
            boolean hasMoreData = true;

            while (hasMoreData) {
                String url = baseUrl.replace("{page}", String.valueOf(page));
                String response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class).getBody();

                if (response == null || response.isEmpty() || "null".equals(response)) {
                    hasMoreData = false;
                    break;
                }

                // 解析JSON数组
                JsonNode dataNode = objectMapper.readTree(response);
                if (dataNode.isArray() && dataNode.isEmpty()) {
                    hasMoreData = false;
                    break;
                }

                for (JsonNode node : dataNode) {
                    String symbol = node.path("symbol").asText(null); // 格式: sh600000 或 sz000001
                    String name = node.path("name").asText(null);

                    if (symbol == null || symbol.isEmpty() || name == null || name.isEmpty()) {
                        continue;
                    }

                    String code = symbol.substring(2); // 去掉sh或sz前缀
                    String market = symbol.startsWith("sh") ? "SH" : "SZ";

                    Stock stock = Stock.builder()
                            .code(code)
                            .name(name)
                            .market(market)
                            .build();

                    allStocks.add(stock);
                    totalCount++;
                }

                page++;
                log.debug("第{}页获取到{}条数据", page - 1, dataNode.size());

                // 如果返回数据少于5000条，说明是最后一页
                if (dataNode.size() < 5000) {
                    hasMoreData = false;
                }
            }

            // 清空旧数据并插入新数据（全量同步）
            if (!allStocks.isEmpty()) {
                LocalDate today = LocalDate.now();
                for (Stock stock : allStocks) {
                    stock.setLastSyncTime(today);
                }
                stockRepository.deleteAll();
                stockRepository.saveAll(allStocks);
            }

            long endTime = System.currentTimeMillis();
            log.info("A股股票列表同步完成，共同步 {} 只股票，耗时: {}ms", totalCount, endTime - startTime);

        } catch (Exception e) {
            log.error("同步股票列表失败", e);
            // 不抛出异常，避免阻止应用启动
        }
    }
}
