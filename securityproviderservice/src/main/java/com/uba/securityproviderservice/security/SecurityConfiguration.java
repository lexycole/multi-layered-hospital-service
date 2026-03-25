package com.uba.securityproviderservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SecurityConfiguration {

	private static final Logger log = LoggerFactory.getLogger(SecurityConfiguration.class);

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityWebFilterChain configureResourceServer(ServerHttpSecurity httpSecurity) throws Exception {
		log.info("Security filter chain initialized");
		return httpSecurity
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers("/hello", "/welcome").permitAll()
						.pathMatchers(HttpMethod.GET, "/api/doctors/**", "/api/doctors-values/**").authenticated()
						.pathMatchers("/api/hospitals-security/**").permitAll()
						.pathMatchers("/actuator/health/**").permitAll()
						.anyExchange().authenticated()
				)
				.oauth2ResourceServer(oauth2 -> oauth2
						.jwt(jwt -> {})
				)
				.build();
	}
}