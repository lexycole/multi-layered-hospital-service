package com.uba.hospitalfinddoctors.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class InterserviceConfig {
	@Bean
	RestTemplate restTemplate() {
		return new RestTemplate();
	}
}