package com.uba.hospitalfinddoctors.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class InterserviceConfig {
/* added for interservice communication with load balancer and zipkin tracing */
	@Bean
	public RestTemplate getRestTemplate(RestTemplateBuilder builder) {
		return builder.build();
	}
	// RestTemplate restTemplate() {
	// 	return new RestTemplate();
	// }
}