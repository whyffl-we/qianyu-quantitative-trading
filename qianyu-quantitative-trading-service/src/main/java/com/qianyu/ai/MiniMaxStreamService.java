package com.qianyu.ai;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.common.config.MiniMaxConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MiniMax AI流式服务。
 * <p>
 * 使用SSE实现流式返回给前端。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Slf4j
@Service
public class MiniMaxStreamService {

    private static final String API_URL = "https://api.minimax.chat/v1/text/chatcompletion_v2";

    private final MiniMaxConfig miniMaxConfig;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public MiniMaxStreamService(MiniMaxConfig miniMaxConfig, ObjectMapper objectMapper) {
        this.miniMaxConfig = miniMaxConfig;
        this.objectMapper = objectMapper;
    }

    /**
     * 流式生成策略。
     *
     * @param userInput 用户输入
     * @param emitter   SseEmitter
     */
    public void streamGenerateStrategy(String userInput, SseEmitter emitter) {
        if (!miniMaxConfig.isConfigured()) {
            try {
                emitter.send(SseEmitter.event().name("error").data("MiniMax API未配置，请设置MINIMAX_TOKEN环境变量"));
                emitter.complete();
            } catch (Exception e) {
                log.error("发送错误失败", e);
            }
            return;
        }

        executor.execute(() -> {
            try {
                String prompt = buildStrategyPrompt(userInput);

                // 构造请求体
                String jsonBody = buildRequestBody(prompt);

                // 发起流式请求
                HttpResponse response = HttpRequest.post(API_URL)
                        .header("Authorization", "Bearer " + miniMaxConfig.getToken())
                        .header("Content-Type", "application/json")
                        .body(jsonBody)
                        .timeout(60000)  // 60秒超时
                        .execute();

                // 读取流 - 累积完整JSON后一次性发送
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.bodyStream(), StandardCharsets.UTF_8))) {

                    StringBuilder fullText = new StringBuilder();
                    StringBuilder multiLineBuffer = new StringBuilder();
                    boolean inMultiLine = false;

                    String line;
                    while ((line = reader.readLine()) != null) {
                        // 结束标志
                        if ("data:[DONE]".equals(line) || line.startsWith("data:[DONE]")) {
                            break;
                        }

                        // 跳过非data行
                        if (!line.startsWith("data:")) {
                            continue;
                        }

                        String jsonStr = line.substring(5).trim();

                        // 结束标志
                        if ("[DONE]".equals(jsonStr)) {
                            break;
                        }

                        // 检查是否是完整的JSON（以}结尾）
                        if (jsonStr.endsWith("}")) {
                            String text = extractText(jsonStr);
                            if (text != null && !text.isEmpty()) {
                                fullText.append(text);
                            }
                            inMultiLine = false;
                        } else if (jsonStr.startsWith("{")) {
                            // 多行JSON的开始
                            multiLineBuffer.setLength(0);
                            multiLineBuffer.append(jsonStr);
                            inMultiLine = true;
                        } else if (inMultiLine) {
                            // 多行JSON的继续行
                            multiLineBuffer.append("\n").append(line.trim());
                            String current = multiLineBuffer.toString();
                            if (current.endsWith("}") || current.contains("\"content\":")) {
                                String text = extractTextFromMultiLine(current);
                                if (text != null && !text.isEmpty()) {
                                    fullText.append(text);
                                }
                                multiLineBuffer.setLength(0);
                                inMultiLine = false;
                            }
                        }
                    }

                    // 一次性发送完整JSON
                    String completeJson = fullText.toString();
                    log.info("AI返回完整JSON长度: {}, 内容: {}", completeJson.length(),
                        completeJson.length() > 300 ? completeJson.substring(0, 300) + "..." : completeJson);

                    if (!completeJson.isEmpty()) {
                        // Base64编码后发送
                        byte[] bytes = completeJson.getBytes(StandardCharsets.UTF_8);
                        String base64 = Base64.getEncoder().encodeToString(bytes);
                        String safeBase64 = base64.replaceAll("[\\r\\n]", "");
                        emitter.send(SseEmitter.event().data(safeBase64));
                    }
                    emitter.send(SseEmitter.event().name("done").data(""));
                }

                emitter.complete();

            } catch (Exception e) {
                log.error("流式生成策略失败", e);
                try {
                    emitter.send(SseEmitter.event().name("error").data("生成失败: " + e.getMessage()));
                } catch (Exception ignored) {
                }
                emitter.completeWithError(e);
            }
        });
    }

    /**
     * 构建请求体JSON。
     */
    private String buildRequestBody(String prompt) {
        try {
            return objectMapper.writeValueAsString(new StrategyRequest(prompt));
        } catch (Exception e) {
            throw new RuntimeException("构建请求体失败", e);
        }
    }

    /**
     * 从流式响应中提取文本。
     */
    private String extractText(String jsonStr) {
        try {
            JsonNode node = objectMapper.readTree(jsonStr);
            JsonNode choices = node.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode choice = choices.get(0);
                // MiniMax流式格式使用 delta.content
                JsonNode delta = choice.path("delta");
                if (!delta.isMissingNode()) {
                    return delta.path("content").asText();
                }
                // 兼容非流式格式
                JsonNode messages = choice.path("messages");
                if (!messages.isMissingNode()) {
                    return messages.path("content").asText();
                }
            }
        } catch (Exception e) {
            log.warn("解析流式响应失败: {}", jsonStr);
        }
        return null;
    }

    /**
     * 从多行JSON片段中提取文本内容。
     * 用于处理MiniMax流式返回的多行data块。
     */
    private String extractTextFromMultiLine(String multiLineStr) {
        // 直接解析JSON，更安全地处理Unicode字符
        return extractText(multiLineStr);
    }

    /**
     * 构建策略生成的提示词。
     */
    private String buildStrategyPrompt(String userInput) {
        return """
                你是一个量化交易策略专家。请根据用户的需求，生成一个A股量化交易策略。

                要求：
                1. 策略必须符合A股市场的特点
                2. 策略参数必须合理、可执行
                3. 返回的策略配置必须是有效的JSON格式

                用户需求：
                """ + userInput + """

                请返回一个JSON格式的策略配置，包含以下字段：
                - name: 策略名称
                - type: 策略类型（如MA、MACD、RSI、BOLL等）
                - config: 策略参数配置（JSON对象），包含策略所需的具体参数
                - description: 策略描述，说明策略的原理和适用场景

                只返回JSON，不要有其他文字。
                """;
    }

    /**
     * 策略请求体。
     */
    private static class StrategyRequest {
        @JsonProperty("model")
        private String model = "MiniMax-M2.7";

        @JsonProperty("tokens_to_generate")
        private int tokensToGenerate = 2048;

        @JsonProperty("temperature")
        private double temperature = 0.7;

        @JsonProperty("stream")
        private boolean stream = true;

        @JsonProperty("messages")
        private List<Message> messages;

        public StrategyRequest(String prompt) {
            Message msg = new Message();
            msg.setRole("user");
            msg.setContent(prompt);
            this.messages = List.of(msg);
        }

        public String getModel() { return model; }
        public int getTokensToGenerate() { return tokensToGenerate; }
        public double getTemperature() { return temperature; }
        public boolean isStream() { return stream; }
        public List<Message> getMessages() { return messages; }

        public static class Message {
            @JsonProperty("role")
            private String role;

            @JsonProperty("content")
            private String content;

            public String getRole() { return role; }
            public void setRole(String role) { this.role = role; }
            public String getContent() { return content; }
            public void setContent(String content) { this.content = content; }
        }
    }
}
