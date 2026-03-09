package com.weather.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WeatherAgentApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeatherAgentApplication.class, args);
		System.out.println("========================================");
		System.out.println("🌤️  天气助手 Agent 已启动！");
		System.out.println("访问地址: http://localhost:8080/api/weather/ask?question=上海今天需要带伞吗？");
		System.out.println("========================================");
	}

}
