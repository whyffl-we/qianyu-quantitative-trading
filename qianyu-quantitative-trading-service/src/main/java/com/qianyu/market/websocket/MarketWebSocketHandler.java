package com.qianyu.market.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.market.entity.RealtimeQuote;
import com.qianyu.market.service.MarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 行情WebSocket处理器。
 * <p>
 * 处理WebSocket连接、订阅和行情推送。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Slf4j
@Component
public class MarketWebSocketHandler extends TextWebSocketHandler {

    private final MarketService marketService;
    private final ObjectMapper objectMapper;

    /**
     * 所有连接的会话。
     */
    private final Set<WebSocketSession> sessions = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * 订阅的股票代码。
     */
    private final Set<String> subscribedCodes = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public MarketWebSocketHandler(MarketService marketService, ObjectMapper objectMapper) {
        this.marketService = marketService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("WebSocket连接建立：sessionId={}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            String payload = message.getPayload();
            log.info("收到WebSocket消息：sessionId={}, payload={}", session.getId(), payload);

            // 使用JsonNode解析消息，避免泛型擦除问题
            JsonNode rootNode = objectMapper.readTree(payload);
            String type = rootNode.has("type") ? rootNode.get("type").asText() : null;

            if ("subscribe".equals(type)) {
                // 订阅股票
                List<String> codes = extractCodes(rootNode.get("codes"));
                if (codes != null && !codes.isEmpty()) {
                    subscribedCodes.addAll(codes);
                    log.info("订阅股票：codes={}", codes);

                    // 立即发送一次当前行情
                    for (String code : codes) {
                        RealtimeQuote quote = marketService.getRealtimeQuote(code);
                        if (quote != null) {
                            sendQuote(session, quote);
                        }
                    }
                }
            } else if ("unsubscribe".equals(type)) {
                // 取消订阅
                List<String> codes = extractCodes(rootNode.get("codes"));
                if (codes != null && !codes.isEmpty()) {
                    subscribedCodes.removeAll(codes);
                    log.info("取消订阅：codes={}", codes);
                }
            } else if ("getQuote".equals(type)) {
                // 获取指定股票行情
                String code = rootNode.has("code") ? rootNode.get("code").asText() : null;
                if (code != null) {
                    RealtimeQuote quote = marketService.getRealtimeQuote(code);
                    if (quote != null) {
                        sendQuote(session, quote);
                    }
                }
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败：sessionId={}", session.getId(), e);
        }
    }

    /**
     * 从JsonNode中提取股票代码列表。
     */
    private List<String> extractCodes(JsonNode codesNode) {
        if (codesNode == null || !codesNode.isArray()) {
            return null;
        }
        List<String> codes = new ArrayList<>();
        for (JsonNode node : codesNode) {
            codes.add(node.asText());
        }
        return codes;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("WebSocket连接关闭：sessionId={}, status={}", session.getId(), status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        sessions.remove(session);
        log.error("WebSocket传输错误：sessionId={}", session.getId(), exception);
    }

    /**
     * 定时推送行情数据。
     * 每隔1分钟推送一次订阅的股票行情。
     * 仅在A股开盘时间内执行：9:30-11:30, 13:00-15:00
     */
    @Scheduled(fixedRate = 60000)
    public void pushQuotes() {
        // 检查是否在开盘时间内
        if (!isMarketOpen()) {
            return;
        }

        if (subscribedCodes.isEmpty() || sessions.isEmpty()) {
            return;
        }

        log.info("定时推送行情，订阅股票数：{}", subscribedCodes.size());

        for (String code : subscribedCodes) {
            try {
                RealtimeQuote quote = marketService.getRealtimeQuote(code);
                if (quote != null) {
                    broadcastQuote(quote);
                }
            } catch (Exception e) {
                log.error("推送行情失败：code={}", code, e);
            }
        }
    }

    /**
     * 判断当前是否在开盘时间内。
     * 上午：9:30 - 11:30
     * 下午：13:00 - 15:00
     */
    private boolean isMarketOpen() {
        LocalTime now = LocalTime.now();
        LocalTime morningOpen = LocalTime.of(9, 30);
        LocalTime morningClose = LocalTime.of(11, 30);
        LocalTime afternoonOpen = LocalTime.of(13, 0);
        LocalTime afternoonClose = LocalTime.of(15, 0);

        boolean isMorning = !now.isBefore(morningOpen) && !now.isAfter(morningClose);
        boolean isAfternoon = !now.isBefore(afternoonOpen) && !now.isAfter(afternoonClose);

        return isMorning || isAfternoon;
    }

    /**
     * 广播行情给所有会话。
     */
    private void broadcastQuote(RealtimeQuote quote) {
        try {
            QuoteMessage message = QuoteMessage.builder()
                    .type("quote")
                    .data(quote)
                    .build();
            String json = objectMapper.writeValueAsString(message);

            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(json));
                    } catch (IOException e) {
                        log.error("发送WebSocket消息失败：sessionId={}", session.getId(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("广播行情失败：code={}", quote.getStockCode(), e);
        }
    }

    /**
     * 发送行情给指定会话。
     */
    private void sendQuote(WebSocketSession session, RealtimeQuote quote) {
        try {
            QuoteMessage message = QuoteMessage.builder()
                    .type("quote")
                    .data(quote)
                    .build();
            String json = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(json));
        } catch (IOException e) {
            log.error("发送行情失败：sessionId={}, code={}", session.getId(), quote.getStockCode(), e);
        }
    }

    /**
     * 行情消息结构（用于发送）。
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class QuoteMessage {
        private String type;
        private RealtimeQuote data;
    }
}
