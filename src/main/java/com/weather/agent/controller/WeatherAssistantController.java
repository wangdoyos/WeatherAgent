package com.weather.agent.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 天气助手控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherAssistantController {

    private final ChatClient chatClient;

    /**
     * 聊天接口（支持自然语言查询）
     *
     * 示例：
     * - 上海今天需要带伞吗？
     * - 明天北京天气怎么样？
     * - 杭州今天穿什么衣服合适？
     */
    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {
        log.info("收到用户查询: {}", request.getMessage());

        try {
            // 链式调用 ChatClient
            String response = chatClient
                    .prompt()
                    .user(request.getMessage())
                    .call()
                    .content();

            // 流式响应（打字机效果）
            Flux<String> flux = chatClient.prompt()
                    .user(request.getMessage())
                    .stream()
                    .content();

            log.info("AI 响应: {}", response);
            return response;

        } catch (Exception e) {
            log.error("聊天异常", e);
            return "抱歉，查询过程中出现异常，请稍后重试。错误信息：" + e.getMessage();
        }
    }

    @PostMapping(value = "/chatStream", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<String> chatStream(@RequestBody ChatRequest request) {
        log.info("收到用户查询: {}", request.getMessage());

        try {
            // 流式响应（打字机效果）
            return chatClient.prompt()
                    .user(request.getMessage())
                    .stream()
                    .content();

        } catch (Exception e) {
            log.error("聊天异常", e);
            return Flux.just("抱歉，查询过程中出现异常，请稍后重试。错误信息：" + e.getMessage());
        }
    }

    /**
     * 简单 GET 接口（快速测试）
     */
    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        log.info("GET 请求查询: {}", question);
        // 基础调用
        return chatClient.prompt().user(question).call().content();
    }

    /**
     * 聊天请求参数
     */
    @lombok.Data
    public static class ChatRequest {
        private String message;
    }
}