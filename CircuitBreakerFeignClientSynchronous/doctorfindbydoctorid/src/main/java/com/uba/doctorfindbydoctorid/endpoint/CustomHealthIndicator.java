package com.uba.doctorfindbydoctorid.endpoint;

import java.net.Socket;
import java.net.URL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class CustomHealthIndicator implements HealthIndicator {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(CustomHealthIndicator.class);

	private static final String URL = "http://doctorfindid";
    @Override
    public Health health() {
        logger.info("Starting health check for URL: {}", URL);
        try (Socket socket = new Socket(new java.net.URL(URL).getHost(), 8761)) {
            logger.info("Attempting socket connection to host: {} on port: {}", 
                    new java.net.URL(URL).getHost(), 8761);
            logger.info("Connection established. Remote address: {}", 
                    socket.getRemoteSocketAddress());
            logger.info("Health check successful for: {}", URL);
        } catch (Exception e) {
            logger.error("Health check failed for: {}. Reason: {}", URL, e.getMessage(), e);
            return Health.down()
                    .withDetail("Docker connection is down", e.getMessage())
                    .build();
        }
        return Health.up().build();
    }
}

