// config/GatewayRouting.java
package com.uba.hospdoctapigateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class GatewayRouting {
    private static final Logger logger = LoggerFactory.getLogger(GatewayRouting.class);
    @Bean
    public RouteLocator configureRoute(RouteLocatorBuilder builder) {
        logger.info("Initializing Gateway Routing configuration...1");
        
        return builder.routes()

            .route("hospital_route", r -> r
                .path("/hospitals/**")
                .filters(f -> f.rewritePath(
                    "/hospitals/(?<id>.*)",
                    // "/api/hospitals-feign/${id}"
                    "/api/hospitals-circuit-breaker/${id}"

                ))
                .uri("http://hospitalfinddoctors:9091")) // On postman: http://localhost:9097/hospitals/10

            .route("doctor_route", r -> r
                .path("/doctors/**")
                .filters(f -> f.rewritePath(
                    "/doctors/(?<id>.*)",
                    "/api/doctors/${id}"
                ))
                // .filters(f -> f.addRequestHeader("sort", "Medicine"))
                .uri("http://doctorfindbyid:8085"))

            .build();
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        logger.info("Initializing Gateway Routing configuration 2...");
        return builder.routes()
                .route("httpbin_route", r -> r
                        .path("/httpbin/**")
                        .filters(f -> f.rewritePath("/httpbin/(?<segment>.*)", "/${segment}"))
                        .uri("https://httpbin.org"))
                // Add more routes as needed
                .build();
    }
}
