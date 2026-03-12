package com.weather.agent.service;

import com.alibaba.fastjson2.JSON;
import com.weather.agent.model.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * 天气查询服务（调用和风天气 API）
 */
@Slf4j
@Service
public class WeatherService {

    private final WebClient webClient;

    @Value("${weather.api.key}")
    private String apiKey;

    public WeatherService(
            WebClient.Builder webClientBuilder,
            @Value("${weather.api.base-url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * 查询指定城市的天气
     * 使用 @Tool 注解标记为 AI 可调用的函数
     */
    @Tool(
            name = "getWeather",
            description = "查询指定城市在特定日期的天气状况，包括温度、湿度、降水概率等信息。当用户询问天气、气温、气候、是否需要带伞等问题时调用此函数。"
    )
    public WeatherResponse getWeather(
            @ToolParam(description = "城市名称，如北京、上海、杭州") String city,
            @ToolParam(description = "查询日期，如今天、明天、具体日期2024-08-22") String date
    ) {
        log.info("查询天气: 城市={}, 日期={}", city, date);

        try {
            // 1. 解析日期
            String queryDate = parseDate(date);

            // 2. 获取城市 ID（简化版，实际需要调用城市搜索 API）
            String cityId = getCityId(city);
            if (cityId == null) {
                log.warn("未找到城市: {}", city);
                return createErrorResponse(city, date, "未找到该城市");
            }

            // 3. 调用和风天气 API
            WeatherResponse response = callWeatherApi(cityId, queryDate);
            if (response == null) {
                return createErrorResponse(city, date, "天气数据获取失败");
            }

            log.info("天气查询成功: {}", response);
            return response;

        } catch (Exception e) {
            log.error("天气查询异常", e);
            return createErrorResponse(city, date, "查询异常: " + e.getMessage());
        }
    }

    /**
     * 解析日期（支持"今天"、"明天"、具体日期）
     */
    private String parseDate(String date) {
        if (date == null || date.isEmpty() || "今天".equals(date)) {
            return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } else if ("明天".equals(date)) {
            return LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } else {
            // 尝试解析具体日期
            try {
                return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (Exception e) {
                return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            }
        }
    }

    /**
     * 获取城市 ID（简化版，实际需要调用城市搜索 API）
     */
    private String getCityId(String cityName) {
        // 简化映射，实际应该调用API，文档： https://dev.qweather.com/docs/api/geoapi/city-lookup/
        Map<String, String> cityMap = new HashMap<>();
        cityMap.put("北京", "101010100");
        cityMap.put("上海", "101020100");
        cityMap.put("杭州", "101210101");
        cityMap.put("广州", "101280101");
        cityMap.put("深圳", "101280601");

        return cityMap.get(cityName);
    }

    /**
     * 调用和风天气 API
     */
    private WeatherResponse callWeatherApi(String cityId, String date) {
        try {
            // 调用实时天气 API
            // 私有域名通过 Header 传递 API Key
            String url = String.format("/weather/now?location=%s", cityId);

            Mono<WeatherApiResponse> responseMono = webClient
                    .get()
                    .uri(url)
                    .header("X-QW-Api-Key", apiKey)
                    .retrieve()
                    .bodyToMono(WeatherApiResponse.class);

            WeatherApiResponse apiResponse = responseMono.block();

            // 打印 API 响应 JSON
            log.info("和风天气 API 响应: {}", JSON.toJSONString(apiResponse));

            if (apiResponse != null && apiResponse.getCode().equals("200")) {
                WeatherApiResponse.Now now = apiResponse.getNow();
                return new WeatherResponse(
                        apiResponse.getBasic() == null ? null : apiResponse.getBasic().getLocation(),
                        date,
                        now.getText(),
                        now.getTemp(),
                        now.getHumidity(),
                        now.getPrecip(),
                        now.getWindSpeed(),
                        now.getVis()
                );
            }

            return null;

        } catch (Exception e) {
            log.error("调用天气 API 失败", e);
            return null;
        }
    }

    /**
     * 创建错误响应
     */
    private WeatherResponse createErrorResponse(String city, String date, String error) {
        return new WeatherResponse(city, date, "未知", "0", "0", "0", "0", "0");
    }

    /**
     * 和风天气 API 响应结构
     */
    @lombok.Data
    static class WeatherApiResponse {
        private String code;
        private Basic basic;
        private Now now;

        @lombok.Data
        static class Basic {
            private String location;
        }

        @lombok.Data
        static class Now {
            // 天气状况
            private String text;
            // 温度
            private String temp;
            // 湿度
            private String humidity;
            // 降水
            private String precip;
            // 风速
            @com.fasterxml.jackson.annotation.JsonProperty("windSpeed")
            private String windSpeed;
            // 能见度
            private String vis;
        }
    }
}