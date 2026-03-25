// package com.uba.hospdoctapigateway.filters;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.cloud.gateway.filter.GatewayFilterChain;
// import org.springframework.cloud.gateway.filter.GlobalFilter;
// import org.springframework.core.Ordered;
// import org.springframework.core.io.buffer.DataBuffer;
// import org.springframework.core.io.buffer.DataBufferFactory;
// import org.springframework.core.io.buffer.DataBufferUtils;
// import org.springframework.http.server.reactive.ServerHttpRequest;
// import org.springframework.http.server.reactive.ServerHttpResponse;
// import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
// import org.springframework.stereotype.Component;
// import org.springframework.web.server.ServerWebExchange;

// import reactor.core.publisher.Flux;
// import reactor.core.publisher.Mono;

// import java.nio.charset.StandardCharsets;
// import org.reactivestreams.Publisher;

// @Component
// public class MyLoggingFilter implements GlobalFilter, Ordered {

//     final Logger logger = LoggerFactory.getLogger(MyLoggingFilter.class);

//     @Override
//     public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//         // PRE-FILTER: Log request details
//         logger.info("========== PRE-FILTER ==========");
//         logger.info("Global Pre Filter executed");
        
//         ServerHttpRequest request = exchange.getRequest();
//         logger.info("Path: {}", request.getPath());
//         logger.info("Remote Address: {}", request.getRemoteAddress());
//         logger.info("Method: {}", request.getMethod());
//         logger.info("URI: {}", request.getURI());
//         logger.info("Headers: {}", request.getHeaders());
        
//         // Log query parameters if any
//         logger.info("Query Params: {}", request.getQueryParams());
        
//         // Log cookies if any
//         logger.info("Cookies: {}", request.getCookies());
        
//         logger.info("================================");

//         // Create a copy of the response to capture the body
//         ServerHttpResponse originalResponse = exchange.getResponse();
//         DataBufferFactory bufferFactory = originalResponse.bufferFactory();
        
//         // Create a decorated response that captures the body
//         ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
//             @Override
//             public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
//                 if (body instanceof Flux) {
//                     Flux<? extends DataBuffer> fluxBody = (Flux<? extends DataBuffer>) body;
//                     return super.writeWith(fluxBody.map(dataBuffer -> {
//                         // Capture the response body
//                         byte[] content = new byte[dataBuffer.readableByteCount()];
//                         dataBuffer.read(content);
                        
//                         // Log the response body
//                         String responseBody = new String(content, StandardCharsets.UTF_8);
//                         logger.info("========== RESPONSE BODY ==========");
//                         logger.info("Response Body: {}", responseBody);
//                         logger.info("===================================");
                        
//                         // Release the original buffer and create a new one with the same content
//                         DataBufferUtils.release(dataBuffer);
//                         return bufferFactory.wrap(content);
//                     }));
//                 }
//                 return super.writeWith(body);
//             }
            
//             @Override
//             public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body) {
//                 return writeWith(Flux.from(body).flatMapSequential(p -> p));
//             }
//         };

//         // Use the decorated response
//         ServerWebExchange mutatedExchange = exchange.mutate()
//             .response(decoratedResponse)
//             .build();

//         return chain.filter(mutatedExchange)
//             .then(Mono.fromRunnable(() -> {
//                 // POST-FILTER: Log response completion
//                 logger.info("========== POST-FILTER ==========");
//                 logger.info("Post Global Filter - Response completed");
//                 logger.info("Final Response Status Code: {}", originalResponse.getStatusCode());
//                 logger.info("Final Response Headers: {}", originalResponse.getHeaders());
//                 logger.info("==================================");
//             }));
//     }

//     @Override
//     public int getOrder() {
//         return -1;
//     }
// }