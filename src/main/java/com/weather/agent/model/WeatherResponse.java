package com.weather.agent.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 天气响应数据（来自第三方 API）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponse {
    /**
     * 城市
     */
    private String city;
    /**
     * 日期
     */
    private String date;
    /**
     * 天气状况：晴、多云、小雨等
     */
    private String condition;
    /**
     * 温度（摄氏度）
     */
    private String temperature;
    /**
     * 湿度（百分比）
     */
    private String humidity;
    /**
     * 降水概率（百分比）
     */
    private String precipitation;
    /**
     * 风速（km/h）
     */
    private String windSpeed;
    /**
     * 能见度（km）
     */
    private String visibility;
}
