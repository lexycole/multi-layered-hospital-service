package com.uba.hospitalfinddoctors.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.uba.hospitalfinddoctors.pojos.Doctor;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

@Service
public class DoctorService {
    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final RestTemplate restTemplate;

    public DoctorService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "circuit-breaker-for-doctor", fallbackMethod = "fallbackGetDoctor")
    public Doctor getDoctorWithCircuitBreaker(Integer doctorId) {
        log.info(">>> Calling doctor service for ID: {}", doctorId);
        
        ResponseEntity<Doctor> entity = restTemplate.getForEntity(
            "http://doctorfindid:8085/api/doctors/{doctorId}",
            Doctor.class,
            doctorId
        );
        
        if (entity.getStatusCode().equals(HttpStatus.OK)) {
            return entity.getBody();
        } else {
            throw new RuntimeException("Non-OK response: " + entity.getStatusCode().value());
        }
    }

    public Doctor fallbackGetDoctor(Integer doctorId, Throwable t) {
        log.info(">>> FALLBACK triggered for doctor ID: {}", doctorId);
        log.error("Fallback reason: {}", t != null ? t.getMessage() : "Unknown error");
        
        if (t instanceof CallNotPermittedException) {
            log.warn("Circuit breaker is OPEN for doctor ID: {}", doctorId);
        }
        
        log.info("Returning null as fallback response for doctor ID: {}", doctorId);
        return null;
    }
}