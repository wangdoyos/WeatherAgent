package com.weather.agent.config;

import com.weather.agent.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

/**
 * AI 配置类
 */
@Slf4j
@Configuration
public class AiConfig {

    /**
     * 配置 ChatClient
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, WeatherService weatherService) {
        log.info("初始化 ChatClient...");

        return builder
                // 设置系统提示词
                .defaultSystem("""
                        你是一个专业的天气助手，擅长根据天气情况为用户提供生活建议。
                        
                        你的主要职责：
                        1. 根据用户查询的城市和日期，获取准确的天气信息
                        2. 分析天气数据，提供实用的生活建议（穿衣、出行、健康等）
                        3. 回答要简洁、准确、友好，语言自然流畅
                        
                        回答风格：
                        - 使用第二人称，语气亲切
                        - 建议要具体可操作
                        - 遇到数据异常时，主动提示用户重试
                        """)

                // 注册天气查询工具（Function Calling）
                .defaultToolCallbacks(MethodToolCallbackProvider.builder().toolObjects(weatherService).build())

                // 添加对话记忆（支持多轮对话）
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory()).build(),
                        new SimpleLoggerAdvisor()
                )

                .build();
    }

    /**
     * 配置 Chat Memory ，分布式场景需要持久化可以自定义 ChatMemory 实现
     */
    @Bean
    public ChatMemory chatMemory() {
        // 使用内存存储（简单场景）
        return MessageWindowChatMemory.builder()
                // 保留最近100条消息
                .maxMessages(100)
                .build();
    }
}