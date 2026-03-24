package com.qianyu.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qianyu.common.config.MiniMaxConfig;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * MiniMax AI服务。
 * <p>
 * 调用MiniMax API生成量化交易策略。
 * </p>
 *
 * @author qianyu
 * @date 2026/3/20
 */
@Slf4j
@Service
public class MiniMaxService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MiniMaxConfig miniMaxConfig;

    private static final String API_URL = "https://api.minimax.chat/v1/text/chatcompletion_v2";

    public MiniMaxService(MiniMaxConfig miniMaxConfig) {
        this.miniMaxConfig = miniMaxConfig;
    }

    /**
     * 生成量化交易策略。
     *
     * @param userInput 用户输入的需求描述
     * @return 生成的策略JSON字符串
     */
    public String generateStrategy(String userInput) {
        if (!miniMaxConfig.isConfigured()) {
            throw new RuntimeException("MiniMax API未配置，请设置MINIMAX_TOKEN环境变量");
        }

        String prompt = buildStrategyPrompt(userInput);

        try {
            ChatRequest request = new ChatRequest();
            request.setModel("MiniMax-M2.7");
            request.setTokens_to_generate(2048);
            request.setTemperature(0.7);

            Message message = new Message();
            message.setRole("user");
            message.setContent(prompt);
            request.setMessages(List.of(message));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + miniMaxConfig.getToken());

            HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);

            String response = restTemplate.exchange(
                    API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            ).getBody();

            return parseResponse(response);
        } catch (Exception e) {
            log.error("调用MiniMax API失败", e);
            throw new RuntimeException("AI策略生成失败：" + e.getMessage());
        }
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
     * 解析API响应。
     */
    private String parseResponse(String response) throws Exception {
        ChatResponse chatResponse = objectMapper.readValue(response, ChatResponse.class);
        // 检查API错误
        if (chatResponse.getBaseResp() != null && chatResponse.getBaseResp().getStatus_code() != 0) {
            throw new RuntimeException("MiniMax API错误: " + chatResponse.getBaseResp().getStatus_msg());
        }
        if (chatResponse.getChoices() != null && !chatResponse.getChoices().isEmpty()) {
            return chatResponse.getChoices().get(0).getMessages().getContent();
        }
        throw new RuntimeException("MiniMax API返回格式错误");
    }

    /**
     * 聊天请求。
     */
    @Data
    public static class ChatRequest {
        private String model;
        private Integer tokens_to_generate;
        private Double temperature;
        private List<Message> messages;
    }

    /**
     * 消息。
     */
    @Data
    public static class Message {
        private String role;
        private String content;
    }

    /**
     * 聊天响应。
     */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChatResponse {
        private Integer code;
        private String msg;
        private List<Choice> choices;
        private Usage usage;
        private BaseResp base_resp;

        public BaseResp getBaseResp() {
            return base_resp;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Choice {
            private Messages messages;
        }

        @Data
        public static class Messages {
            private String role;
            private String content;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Usage {
            private Integer prompt_tokens;
            private Integer completion_tokens;
            private Integer total_tokens;
        }

        @Data
        public static class BaseResp {
            private Integer status_code;
            private String status_msg;

            public Integer getStatus_code() {
                return status_code;
            }

            public String getStatus_msg() {
                return status_msg;
            }
        }
    }
}
