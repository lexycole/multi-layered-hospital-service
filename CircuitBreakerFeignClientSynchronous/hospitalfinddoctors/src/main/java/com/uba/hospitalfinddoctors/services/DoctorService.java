package com.uba.hospitalfinddoctors.services;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.uba.hospitalfinddoctors.feign.Hospital_Doctor_Feign;
import com.uba.hospitalfinddoctors.pojos.Doctor;
import com.uba.hospitalfinddoctors.pojos.Hospital;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
// import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadFullException;


@Service
public class DoctorService {

    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final Hospital_Doctor_Feign feign_client;

    public DoctorService(Hospital_Doctor_Feign feign_client) {
        this.feign_client = feign_client;
    }

    // 1.0. Circuit Breaker
    // @CircuitBreaker(name = "circuit-breaker-for-doctor", fallbackMethod = "fallbackGetDoctor_circuitbreaker")
    // public Doctor getDoctorWithCircuitBreaker(Integer doctorId) {
    //     log.info(">>> Calling Doctor Service using Feign for ID: {}", doctorId);
    //     ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);
    //     if (entity.getStatusCode().equals(HttpStatus.OK)) {
    //         log.info("Doctor fetched successfully for ID {}", doctorId);
    //         return entity.getBody();
    //     } else {
    //         log.error("Doctor service returned non-OK status: {}", entity.getStatusCode());
    //         throw new RuntimeException("Doctor service error");
    //     }
    // }

    // 1.1. Circuit Breaker fallback
    // public Doctor fallbackGetDoctor_circuitbreaker(Integer doctorId, Throwable t) {
    //     log.error("Fallback triggered for doctorId: {}", doctorId);
    //     if (t instanceof CallNotPermittedException) {
    //         log.error("Circuit breaker OPEN for doctorId: {}", doctorId);
    //     }
    //     log.error("Fallback reason: {}", t.getMessage());
    //     return null;
    // }

    // 2.0. Retry
    // @Retry(name = "retry-for-doctor", fallbackMethod = "fallbackGetDoctor_retry")
    // public Doctor getDoctorWithRetry(Integer doctorId) {
    //     log.info(">>> Calling Doctor Service using Feign retry for ID: {}", doctorId);
    //     // FORCE RETRY, Make sure 100 is in db of docker service stop only the service not the db.
    //     if (doctorId == 100) {
    //         throw new RuntimeException("Manual retry trigger");
    //     }
    //     ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);
    //     if (entity.getStatusCode().equals(HttpStatus.OK)) {
    //         log.info("In getDoctorWithRetry, Doctor fetched successfully for ID {}", doctorId);
    //         return entity.getBody();
    //     } else {
    //         log.error("Doctor service returned non-OK status: {}", entity.getStatusCode());
    //         throw new RuntimeException("Doctor service error");
    //     }
    // }

    // 2.1. Retry fallback
    // public Doctor fallbackGetDoctor_retry(Integer doctorId, Throwable t) {
    //     log.error("Retry Fallback triggered for doctorId: {}", doctorId);
    //     if (t instanceof CallNotPermittedException) {
    //         log.error("Retry for doctorId: {}", doctorId);
    //     }
    //     log.error("Fallback reason: {}", t.getMessage());
    //     return null;
    // }

    // 3.0. Rate Limiter
	// @RateLimiter(name = "rate-limiter-for-doctor", fallbackMethod = "getDoctorFallback_rateLimiter")
    // public Doctor getDoctorWithRateLimiter(Integer doctorId) {
    //     log.info(">>> Calling Doctor Service using Feign rate limiter for ID: {}", doctorId);

    //     ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);
    //     if (entity.getStatusCode().equals(HttpStatus.OK)) {
    //         log.info("In getDoctorWithRateLimiter, Doctor fetched successfully for ID {}", doctorId);
    //         return entity.getBody();
    //     } else {
    //         log.error("Doctor service returned non-OK status: {}", entity.getStatusCode());
    //         throw new RuntimeException("Doctor service error");
    //     }
    // }

    // 3.1. Rate Limiter fallback
    // public Doctor getDoctorFallback_rateLimiter(Integer doctorId, Throwable t) {
    //     log.error("Fallback triggered for doctorId: {}", doctorId);
    //     if (t instanceof CallNotPermittedException) {
    //         log.error("Circuit breaker OPEN - doctor service unavailable for doctorId: {}", doctorId);
    //     } 
    //     else if (t instanceof io.github.resilience4j.ratelimiter.RequestNotPermitted) {
    //         log.error("RATE LIMITER TRIGGERED - Too many requests for doctorId: {}", doctorId);
    //         throw (io.github.resilience4j.ratelimiter.RequestNotPermitted) t;
    //     } 
    //     else {
    //         log.error("Other error type: {}", t.getClass().getSimpleName());
    //     }
    //     log.error("Fallback reason: {}", t.getMessage());
    //     log.error("Exception type: {}", t.getClass().getSimpleName());
    //     return null;
    // }

    // 4.0 Bulk-Head semaphore-based
    // @Bulkhead(name = "bulkhead-for-doctor", fallbackMethod = "getDoctorFallback_bulkhead")
    // public Doctor getDoctorWithBulkhead(Integer doctorId) {
    //     log.info(">>> Calling Doctor Service using Feign Bulkhead for ID: {}", doctorId);
    //     // ---- Add the fake trigger here for testing ----
    //     if (doctorId == 100) { // fake trigger
    //         io.github.resilience4j.bulkhead.Bulkhead bulkhead = 
    //             io.github.resilience4j.bulkhead.Bulkhead.ofDefaults("bulkhead-for-doctor");
    //         throw io.github.resilience4j.bulkhead.BulkheadFullException.createBulkheadFullException(bulkhead);
    //     }

    //     ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);
    //     return entity.getBody();
    // }

    // 4.1 Bulk-Head fallback
    // public Doctor getDoctorFallback_bulkhead(Integer doctorId, Throwable t) {
    //     log.error("Fallback triggered for doctorId: {}", doctorId);
    //     if (t instanceof CallNotPermittedException) {
    //         log.error("Circuit breaker OPEN - doctor service unavailable for doctorId: {}", doctorId);
    //     } 
    //     else if (t instanceof BulkheadFullException) {
    //         log.error("BULKHEAD FULL - Too many concurrent requests for doctorId: {}", doctorId);
    //         log.error("Bulkhead configuration exceeded (SemaphoreBulkhead)");
    //         log.error("No more concurrent calls permitted");
    //         throw (BulkheadFullException) t;
    //     } 
    //     else {
    //         log.error("Other error type: {}", t.getClass().getSimpleName());
    //     }
    //     log.error("Fallback reason: {}", t.getMessage());
    //     log.error("Exception type: {}", t.getClass().getSimpleName());
    //     return null;
    // }

    // 5.0. Thread Pool Bulk-Head
    // @Bulkhead(name = "bulkhead-for-doctor",
    //         type = Bulkhead.Type.THREADPOOL,
    //         fallbackMethod = "getDoctorFallback_threadpool")
    // public CompletableFuture<Doctor> getDoctorWithThreadPoolBulkhead(Integer doctorId) {
    //     String thread = Thread.currentThread().getName();
    //     log.info(">>> [THREADPOOL-BULKHEAD] Executing in thread: {}", thread);
    //     log.info(">>> [THREADPOOL-BULKHEAD] Calling Feign client for doctorId={}", doctorId);

    //     ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);

    //     if (entity.getStatusCode().equals(HttpStatus.OK)) {
    //         log.info(">>> [THREADPOOL-BULKHEAD] Feign SUCCESS | doctorId={} | thread={}", doctorId, thread);
    //         return CompletableFuture.completedFuture(entity.getBody());  // ← wrap in CompletableFuture
    //     } else {
    //         log.error(">>> [THREADPOOL-BULKHEAD] Feign FAILED | status={}", entity.getStatusCode());
    //         throw new RuntimeException("Doctor service error: " + entity.getStatusCode());
    //     }
    // }

    // // 5.1. ThreadPool fallback — signature must also return CompletableFuture
    // public CompletableFuture<Doctor> getDoctorFallback_threadpool(Integer doctorId, Throwable t) {
    //     String thread = Thread.currentThread().getName();
    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] ==============================");
    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] doctorId={} | thread={}", doctorId, thread);
    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Exception: {}", t.getClass().getSimpleName());
    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Message:   {}", t.getMessage());

    //     if (t instanceof BulkheadFullException) {
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] ❌ THREAD POOL EXHAUSTED");
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] maxThreadPoolSize=3 all busy");
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Request rejected — no free thread");
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] ==============================");
    //         throw (BulkheadFullException) t;  // let controller catch it
    //     } else if (t instanceof CallNotPermittedException) {
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Circuit breaker OPEN");
    //     } else {
    //         log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Other error: {}", t.getClass().getSimpleName());
    //     }

    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] Returning null (degraded) | doctorId={}", doctorId);
    //     log.error(">>> [THREADPOOL-BULKHEAD FALLBACK] ==============================");
    //     return CompletableFuture.completedFuture(null);  // ← wrap null in CompletableFuture
    // }


    // 6.0. TimeLimiter
    @TimeLimiter(name = "timelimiter-for-doctor", fallbackMethod = "fallbackGetDoctor_timelimiter")
    public CompletableFuture<Doctor> getDoctorWithTimeLimiter(Integer doctorId) {
        return CompletableFuture.supplyAsync(() -> {
            ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctorId);
            if (entity.getStatusCode().equals(HttpStatus.OK)) {
                return entity.getBody();
            }
            throw new RuntimeException("Doctor service error");
        });
    }

    // 6.1. Completable Future fallback
    public CompletableFuture<Doctor> fallbackGetDoctor_timelimiter(Integer doctorId, Throwable t) {
        log.error("Completable future failed reason: {}", t.getMessage());
        return CompletableFuture.completedFuture(null);
    }

}