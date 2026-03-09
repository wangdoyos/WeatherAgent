package com.weather.agent.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.Data;

/**
 * 天气查询请求参数
 */
@Data
public class WeatherRequest {

    @JsonProperty("city")
    @JsonPropertyDescription("城市名称，如北京、上海、杭州")
    private String city;

    @JsonProperty("date")
    @JsonPropertyDescription("查询日期，如今天、明天、具体日期2024-08-22")
    private String date;
}
