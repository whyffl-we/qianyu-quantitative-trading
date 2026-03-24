package com.qianyu.market.service.impl;

import com.qianyu.market.entity.KlineData;
import com.qianyu.market.entity.MarketData;
import com.qianyu.market.entity.RealtimeQuote;
import com.qianyu.market.service.MarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 行情服务实现类。
 * <p>
 * 提供行情数据获取，支持模拟数据和真实API。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class MarketServiceImpl implements MarketService {

    private final RestTemplate restTemplate;

    public MarketServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 股票基本信息缓存。
     */
    private static final Map<String, String> STOCK_NAMES = new ConcurrentHashMap<>();

    static {
        // 上海主板
        STOCK_NAMES.put("600000", "浦发银行");
        STOCK_NAMES.put("600004", "白云机场");
        STOCK_NAMES.put("600009", "上海机场");
        STOCK_NAMES.put("600011", "华能国际");
        STOCK_NAMES.put("600015", "华夏银行");
        STOCK_NAMES.put("600016", "民生银行");
        STOCK_NAMES.put("600018", "上港集团");
        STOCK_NAMES.put("600019", "宝钢股份");
        STOCK_NAMES.put("600028", "中国石化");
        STOCK_NAMES.put("600030", "中信证券");
        STOCK_NAMES.put("600031", "三一重工");
        STOCK_NAMES.put("600036", "招商银行");
        STOCK_NAMES.put("600050", "中国联通");
        STOCK_NAMES.put("600104", "上汽集团");
        STOCK_NAMES.put("600111", "北方稀土");
        STOCK_NAMES.put("600150", "中国船舶");
        STOCK_NAMES.put("600183", "生益科技");
        STOCK_NAMES.put("600196", "复星医药");
        STOCK_NAMES.put("600276", "恒瑞医药");
        STOCK_NAMES.put("600309", "万华化学");
        STOCK_NAMES.put("600519", "贵州茅台");
        STOCK_NAMES.put("600585", "海螺水泥");
        STOCK_NAMES.put("600690", "海尔智家");
        STOCK_NAMES.put("600703", "三安光电");
        STOCK_NAMES.put("600809", "山西汾酒");
        STOCK_NAMES.put("600887", "伊利股份");
        STOCK_NAMES.put("600893", "航发动力");
        STOCK_NAMES.put("600900", "长江电力");
        STOCK_NAMES.put("600905", "三峡能源");
        STOCK_NAMES.put("601006", "大秦铁路");
        STOCK_NAMES.put("601012", "隆基绿能");
        STOCK_NAMES.put("601088", "中国神华");
        STOCK_NAMES.put("601138", "工业富联");
        STOCK_NAMES.put("601166", "兴业银行");
        STOCK_NAMES.put("601186", "中国铁建");
        STOCK_NAMES.put("601211", "国泰君安");
        STOCK_NAMES.put("601225", "陕西煤业");
        STOCK_NAMES.put("601288", "农业银行");
        STOCK_NAMES.put("601318", "中国平安");
        STOCK_NAMES.put("601328", "交通银行");
        STOCK_NAMES.put("601336", "新华保险");
        STOCK_NAMES.put("601390", "中国中铁");
        STOCK_NAMES.put("601398", "工商银行");
        STOCK_NAMES.put("601601", "中国太保");
        STOCK_NAMES.put("601628", "中国人寿");
        STOCK_NAMES.put("601658", "邮储银行");
        STOCK_NAMES.put("601668", "中国建筑");
        STOCK_NAMES.put("601688", "华泰证券");
        STOCK_NAMES.put("601728", "中国电信");
        STOCK_NAMES.put("601857", "中国石油");
        STOCK_NAMES.put("601888", "中国中免");
        STOCK_NAMES.put("601899", "紫金矿业");
        STOCK_NAMES.put("601939", "建设银行");
        STOCK_NAMES.put("601988", "中国银行");
        STOCK_NAMES.put("603259", "药明康德");
        STOCK_NAMES.put("603288", "海天味业");
        STOCK_NAMES.put("603806", "福斯特");
        STOCK_NAMES.put("603986", "兆易创新");
        // 深圳主板
        STOCK_NAMES.put("000001", "平安银行");
        STOCK_NAMES.put("000002", "万科A");
        STOCK_NAMES.put("000063", "中兴通讯");
        STOCK_NAMES.put("000100", "TCL科技");
        STOCK_NAMES.put("000333", "美的集团");
        STOCK_NAMES.put("000538", "云南白药");
        STOCK_NAMES.put("000568", "泸州老窖");
        STOCK_NAMES.put("000651", "格力电器");
        STOCK_NAMES.put("000725", "京东方A");
        STOCK_NAMES.put("000858", "五粮液");
        STOCK_NAMES.put("000876", "新希望");
        STOCK_NAMES.put("000895", "双汇发展");
        STOCK_NAMES.put("000977", "浪潮信息");
        STOCK_NAMES.put("002001", "新和成");
        STOCK_NAMES.put("002027", "分众传媒");
        STOCK_NAMES.put("002142", "宁波银行");
        STOCK_NAMES.put("002230", "科大讯飞");
        STOCK_NAMES.put("002236", "大华股份");
        STOCK_NAMES.put("002304", "洋河股份");
        STOCK_NAMES.put("002371", "北方华创");
        STOCK_NAMES.put("002415", "海康威视");
        STOCK_NAMES.put("002460", "赣锋锂业");
        STOCK_NAMES.put("002475", "立讯精密");
        STOCK_NAMES.put("002594", "比亚迪");
        STOCK_NAMES.put("002714", "牧原股份");
        STOCK_NAMES.put("300001", "特锐德");
        STOCK_NAMES.put("300015", "爱尔眼科");
        STOCK_NAMES.put("300059", "东方财富");
        STOCK_NAMES.put("300122", "智飞生物");
        STOCK_NAMES.put("300124", "汇川技术");
        STOCK_NAMES.put("300274", "阳光电源");
        STOCK_NAMES.put("300496", "中科创达");
        STOCK_NAMES.put("300498", "温氏股份");
        STOCK_NAMES.put("300750", "宁德时代");
        STOCK_NAMES.put("300760", "迈瑞医疗");
    }

    @Override
    public KlineData getKline(String code, String type) {
        log.info("获取K线数据：code={}, type={}", code, type);

        List<KlineData.KlineItem> klineItems = new ArrayList<>();

        // 获取历史数据作为K线
        List<MarketData> historyData = getHistoryData(code, 60);

        for (MarketData data : historyData) {
            klineItems.add(KlineData.KlineItem.builder()
                    .time(data.getTradeDate() != null ? data.getTradeDate().format(DateTimeFormatter.ISO_DATE) : LocalDate.now().toString())
                    .open(data.getOpenPrice())
                    .close(data.getClosePrice())
                    .high(data.getHighPrice())
                    .low(data.getLowPrice())
                    .volume(data.getVolume())
                    .amount(data.getAmount())
                    .build());
        }

        String stockName = STOCK_NAMES.getOrDefault(code, code);

        return KlineData.builder()
                .stockCode(code)
                .stockName(stockName)
                .type(type)
                .data(klineItems)
                .build();
    }

    @Override
    public RealtimeQuote getRealtimeQuote(String code) {
        log.info("获取实时行情：code={}", code);

        try {
            // 新浪财经实时行情接口
            String marketPrefix = code.startsWith("6") ? "sh" : "sz";
            String url = "https://hq.sinajs.cn/list=" + marketPrefix + code;

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            headers.set("Referer", "https://finance.sina.com.cn/");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            String response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class).getBody();

            if (response != null && response.contains("hq_str_")) {
                return parseSinaQuote(code, response);
            }

            log.error("获取新浪行情失败：code={}, response={}", code, response);
            return null;
        } catch (Exception e) {
            log.error("获取实时行情异常：code={}", code, e);
            return null;
        }
    }

    private RealtimeQuote parseSinaQuote(String code, String response) {
        // 格式: var hq_str_sh600000="浦发银行,10.50,10.45,10.55,10.48,10.52,10523456,..."
        int start = response.indexOf("\"");
        int end = response.lastIndexOf("\"");
        if (start == -1 || end == -1 || start >= end) {
            return null;
        }

        String[] fields = response.substring(start + 1, end).split(",");
        if (fields.length < 32) {
            return null;
        }

        String stockName = fields[0];
        BigDecimal openPrice = parseDecimal(fields[1]);
        BigDecimal preClose = parseDecimal(fields[2]);
        BigDecimal currentPrice = parseDecimal(fields[3]);
        BigDecimal highPrice = parseDecimal(fields[4]);
        BigDecimal lowPrice = parseDecimal(fields[5]);
        BigDecimal change = currentPrice.subtract(preClose);
        BigDecimal changeRatio = preClose.compareTo(BigDecimal.ZERO) > 0
                ? change.divide(preClose, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        Long volume = parseLong(fields[8]);
        BigDecimal amount = parseDecimal(fields[9]);
        String time = fields[30];

        return RealtimeQuote.builder()
                .stockCode(code)
                .stockName(stockName)
                .currentPrice(currentPrice)
                .change(change)
                .changeRatio(changeRatio)
                .openPrice(openPrice)
                .highPrice(highPrice)
                .lowPrice(lowPrice)
                .preClose(preClose)
                .volume(volume)
                .amount(amount)
                .time(time)
                .build();
    }

    private BigDecimal parseDecimal(String value) {
        try {
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    @Override
    public List<RealtimeQuote> getRealtimeQuotes(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return Collections.emptyList();
        }
        return codes.stream()
                .map(this::getRealtimeQuote)
                .collect(Collectors.toList());
    }

    @Override
    public List<RealtimeQuote> getAllStocksRealtime() {
        log.info("获取所有A股实时行情");
        return STOCK_NAMES.keySet().stream()
                .map(this::getRealtimeQuote)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(RealtimeQuote::getStockCode))
                .collect(Collectors.toList());
    }

    @Override
    public List<RealtimeQuote> searchStocksRealtime(String keyword) {
        log.info("搜索股票实时行情：keyword={}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStocksRealtime();
        }
        String upperKeyword = keyword.toUpperCase().trim();
        return STOCK_NAMES.entrySet().stream()
                .filter(e -> e.getKey().contains(upperKeyword) || e.getValue().toUpperCase().contains(upperKeyword))
                .map(e -> getRealtimeQuote(e.getKey()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<MarketData> getHistoryData(String code, int days) {
        log.info("获取历史数据：code={}, days={}", code, days);

        List<MarketData> historyData = new ArrayList<>();
        BigDecimal basePrice = getBasePrice(code);
        long currentVolume = 1000000;

        LocalDateTime now = LocalDateTime.now();

        for (int i = days; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);

            // 跳过周末
            if (date.getDayOfWeek().getValue() > 5) {
                continue;
            }

            BigDecimal randomFactor = BigDecimal.valueOf(1 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.1);
            BigDecimal openPrice = basePrice.multiply(randomFactor);
            BigDecimal closePrice = basePrice.multiply(BigDecimal.valueOf(1 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.1));
            BigDecimal highPrice = openPrice.max(closePrice).multiply(BigDecimal.valueOf(1 + ThreadLocalRandom.current().nextDouble() * 0.02));
            BigDecimal lowPrice = openPrice.min(closePrice).multiply(BigDecimal.valueOf(1 - ThreadLocalRandom.current().nextDouble() * 0.02));
            BigDecimal amount = closePrice.multiply(BigDecimal.valueOf(currentVolume));

            historyData.add(MarketData.builder()
                    .stockCode(code)
                    .stockName(STOCK_NAMES.getOrDefault(code, code))
                    .tradeDate(date)
                    .openPrice(openPrice.setScale(2, RoundingMode.HALF_UP))
                    .closePrice(closePrice.setScale(2, RoundingMode.HALF_UP))
                    .highPrice(highPrice.setScale(2, RoundingMode.HALF_UP))
                    .lowPrice(lowPrice.setScale(2, RoundingMode.HALF_UP))
                    .volume(currentVolume)
                    .amount(amount.setScale(2, RoundingMode.HALF_UP))
                    .change(closePrice.subtract(openPrice).setScale(2, RoundingMode.HALF_UP))
                    .changeRatio(closePrice.subtract(openPrice).divide(openPrice, 4, RoundingMode.HALF_UP))
                    .build());

            basePrice = closePrice;
            currentVolume = Math.max(100000, currentVolume + ThreadLocalRandom.current().nextLong(-100000, 100000));
        }

        return historyData;
    }

    /**
     * 获取股票基准价格。
     */
    private BigDecimal getBasePrice(String code) {
        // 根据代码返回不同的基准价格
        switch (code) {
            case "600519": return new BigDecimal("1800.00"); // 贵州茅台
            case "600036": return new BigDecimal("35.00");   // 招商银行
            case "601318": return new BigDecimal("45.00");  // 中国平安
            case "000858": return new BigDecimal("150.00"); // 五粮液
            case "300750": return new BigDecimal("200.00");  // 宁德时代
            case "002594": return new BigDecimal("250.00");  // 比亚迪
            default: return new BigDecimal("10.00");
        }
    }
}
