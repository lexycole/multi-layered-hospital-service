package com.uba.hospitalfinddoctors.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.uba.hospitalfinddoctors.pojos.Doctor;
import com.uba.hospitalfinddoctors.pojos.Hospital;
import com.uba.hospitalfinddoctors.repo.HospitalRepository;
import com.uba.hospitalfinddoctors.services.DoctorService;

import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted; 

@RestController
public class Find_Doctors_in_Hospital_Controller {
    private static final Logger log = LoggerFactory.getLogger(Find_Doctors_in_Hospital_Controller.class);

    @Autowired
    HospitalRepository repo;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    Environment env;

    // 01. Circuit Breaker Feign Endpoint
    // @GetMapping("/hospitals-circuit-breaker-feign/{hospitalId}")
    // ResponseEntity<Hospital> findAllDoctorsInHospitals_circuitBreaker(@PathVariable int hospitalId) {
    //     log.info("Processing request for hospital ID: {}", hospitalId);
    //     Hospital hospital = repo.findHospitalById(hospitalId);
    //     if (hospital == null) {
    //         log.warn("Hospital not found with ID: {}", hospitalId);
    //         return ResponseEntity.notFound().build();
    //     }
    //     List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
    //     log.info("Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);
    //     List<Doctor> doctors = new ArrayList<>();
    //     int successCount = 0;
    //     int failureCount = 0;
    //     for (Integer doctorId : doctorIds) {
    //         try {
    //             Doctor doctor = doctorService.getDoctorWithCircuitBreaker(doctorId);
    //             if (doctor != null) {
    //                 doctors.add(doctor);
    //                 successCount++;
    //             } else {
    //                 failureCount++;
    //                 log.warn("Doctor {} unavailable (fallback)", doctorId);
    //             }
    //         } catch (CallNotPermittedException e) {
    //             failureCount++;
    //             log.error("Circuit breaker OPEN - doctor service unavailable");
    //         } catch (Exception e) {
    //             failureCount++;
    //             log.error("Error fetching doctor ID {} : {}", doctorId, e.getMessage());
    //         }
    //     }
    //     hospital.setDoctors(doctors);
    //     log.info(
    //             "Hospital {}: {}/{} doctors fetched",
    //             hospitalId,
    //             successCount,
    //             doctorIds.size()
    //     );
    //     if (failureCount > 0 && successCount > 0) {
    //         return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
    //     } else if (successCount == 0 && !doctorIds.isEmpty()) {
    //         return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(hospital);
    //     }
    //     return ResponseEntity.ok(hospital);
    // }

    
    // 02. Retry-feign Endpoint 
    // @GetMapping("/hospitals-retry-feign/{hospitalId}")
    // ResponseEntity<Hospital> findAllDoctorsInHospitals_retry(@PathVariable int hospitalId) {
    //     log.info("Retry Method called. Processing request for hospital ID: {}", hospitalId);
    //     Hospital hospital = repo.findHospitalById(hospitalId);
    //     if (hospital == null) {
    //         log.warn("Hospital not found with ID: {}", hospitalId);
    //         return ResponseEntity.notFound().build();
    //     }
    //     List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
    //     log.info("Retry Method called. Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);
    //     List<Doctor> doctors = new ArrayList<>();
    //     int successCount = 0;
    //     int failureCount = 0;
    //     for (Integer doctorId : doctorIds) {
    //         try {
    //             Doctor doctor = doctorService.getDoctorWithRetry(doctorId);
    //             if (doctor != null) {
    //                 doctors.add(doctor);
    //                 successCount++;
    //             } else {
    //                 failureCount++;
    //                 log.warn("Doctor {} unavailable (fallback)", doctorId);
    //             }
    //         } catch (CallNotPermittedException e) {
    //             failureCount++;
    //             log.error("Circuit breaker OPEN - doctor service unavailable");
    //         } catch (Exception e) {
    //             failureCount++;
    //             log.error("Error fetching doctor ID {} : {}", doctorId, e.getMessage());
    //         }
    //     }
    //     hospital.setDoctors(doctors);
    //     log.info(
    //             "Hospital {}: {}/{} doctors fetched",
    //             hospitalId,
    //             successCount,
    //             doctorIds.size()
    //     );
    //     if (failureCount > 0 && successCount > 0) {
    //         return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
    //     } else if (successCount == 0 && !doctorIds.isEmpty()) {
    //         return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(hospital);
    //                    }
    //     return ResponseEntity.ok(hospital);
    // }

    // 03. Rate-limiter Endpoint
    // @GetMapping("/hospitals-rate-limiter/{hospitalId}")
    // ResponseEntity<Hospital> findAllDoctorsInHospitals_rate_limiter(@PathVariable int hospitalId) {
    //     log.info("Rate Limiter Method called. Processing request for hospital ID: {}", hospitalId);
    //     Hospital hospital = repo.findHospitalById(hospitalId);
    //     if (hospital == null) {
    //         log.warn("Hospital not found with ID: {}", hospitalId);
    //         return ResponseEntity.notFound().build();
    //     }
    //     List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
    //     log.info("Rate Limiter Method called. Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);
    //     List<Doctor> doctors = new ArrayList<>();
    //     int successCount = 0;
    //     int failureCount = 0;
    //     int rateLimitCount = 0;
        
    //     for (Integer doctorId : doctorIds) {
    //         try {
    //             Doctor doctor = doctorService.getDoctorWithRateLimiter(doctorId);
    //             if (doctor != null) {
    //                 doctors.add(doctor);
    //                 successCount++;
    //             } else {
    //                 failureCount++;
    //                 log.warn("Doctor {} unavailable (fallback)", doctorId);
    //             }
    //         } catch (RequestNotPermitted e) {  
    //             failureCount++;
    //             rateLimitCount++;
    //         } catch (CallNotPermittedException e) {
    //             failureCount++;
    //             log.error("Circuit breaker OPEN - doctor service unavailable for ID: {}", doctorId);
    //         } catch (Exception e) {
    //             failureCount++;
    //             log.error("Error fetching doctor ID {} : {}", doctorId, e.getMessage());
    //         }
    //     }
    //     hospital.setDoctors(doctors);
    //     log.info(
    //             "Hospital {}: {}/{} doctors fetched, {} rate limited",
    //             hospitalId,
    //             successCount,
    //             doctorIds.size(),
    //             rateLimitCount
    //     );
        
        
    //     if (rateLimitCount > 0 && successCount == 0) {
    //         return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(hospital);
    //     } else if (failureCount > 0 && successCount > 0) {
    //         return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
    //     } else if (successCount == 0 && !doctorIds.isEmpty()) {
    //         return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(hospital);
    //     }
    //     return ResponseEntity.ok(hospital);
    // }

    // 04. SemaphoreBulkHead Bulk-Head Endpoint
    // @GetMapping("/hospitals-semaphore-bulkhead/{hospitalId}")
    // ResponseEntity<Hospital> findAllDoctorsInHospitals_SemaphoreBulkHead(@PathVariable int hospitalId) {
    //     log.info("Bulkhead Method called. Processing request for hospital ID: {}", hospitalId);
    //     Hospital hospital = repo.findHospitalById(hospitalId);
    //     if (hospital == null) {
    //         log.warn("Hospital not found with ID: {}", hospitalId);
    //         return ResponseEntity.notFound().build();
    //     }
    //     List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
    //     log.info("Bulkhead Method called. Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);
    //     List<Doctor> doctors = new ArrayList<>();
    //     int successCount = 0;
    //     int failureCount = 0;
    //     int rateLimitCount = 0;
        
    //     for (Integer doctorId : doctorIds) {
    //         try {
    //             Doctor doctor = doctorService.getDoctorWithBulkhead(doctorId);
    //             if (doctor != null) {
    //                 doctors.add(doctor);
    //                 successCount++;
    //             } else {
    //                 failureCount++;
    //                 log.warn("Doctor {} unavailable (fallback)", doctorId);
    //             }
    //         } catch (RequestNotPermitted e) {  
    //             failureCount++;
    //             rateLimitCount++;
    //         } catch (CallNotPermittedException e) {
    //             failureCount++;
    //             log.error("Circuit breaker OPEN - doctor service unavailable for ID: {}", doctorId);
    //         } catch (Exception e) {
    //             failureCount++;
    //             log.error("Error fetching doctor ID {} : {}", doctorId, e.getMessage());
    //         }
    //     }
    //     hospital.setDoctors(doctors);
    //     log.info(
    //             "Hospital {}: {}/{} doctors fetched, {} rate limited",
    //             hospitalId,
    //             successCount,
    //             doctorIds.size(),
    //             rateLimitCount
    //     );
        
    //     if (rateLimitCount > 0 && successCount == 0) {
    //         return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(hospital);
    //     } else if (failureCount > 0 && successCount > 0) {
    //         return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
    //     } else if (successCount == 0 && !doctorIds.isEmpty()) {
    //         return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(hospital);
    //     }
    //     return ResponseEntity.ok(hospital);
    // }

    // 05. ThreadPoolBulkHead Endpoint
    // @GetMapping("/hospitals-threadpool-bulkhead/{hospitalId}")
    // ResponseEntity<Hospital> findAllDoctorsInHospitals_ThreadPoolBulkHead(@PathVariable int hospitalId) {
    //     log.info("[THREADPOOL-BULKHEAD] Processing request for hospital ID: {}", hospitalId);

    //     Hospital hospital = repo.findHospitalById(hospitalId);
    //     if (hospital == null) {
    //         log.warn("Hospital not found with ID: {}", hospitalId);
    //         return ResponseEntity.notFound().build();
    //     }

    //     List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
    //     log.info("[THREADPOOL-BULKHEAD] Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);

    //     List<Doctor> doctors = new ArrayList<>();
    //     int successCount = 0;
    //     int failureCount = 0;
    //     int rateLimitCount = 0;

    //     for (Integer doctorId : doctorIds) {
    //         try {
    //             // ✅ Call the NEW threadpool method, then .get() to unwrap the CompletableFuture
    //             CompletableFuture<Doctor> future = doctorService.getDoctorWithThreadPoolBulkhead(doctorId);
    //             Doctor doctor = future.get();  // blocks here until the thread pool thread finishes

    //             if (doctor != null) {
    //                 doctors.add(doctor);
    //                 successCount++;
    //                 log.info("[THREADPOOL-BULKHEAD] Doctor {} fetched successfully", doctorId);
    //             } else {
    //                 failureCount++;
    //                 log.warn("[THREADPOOL-BULKHEAD] Doctor {} returned null (fallback)", doctorId);
    //             }

    //         } catch (BulkheadFullException e) {
    //             failureCount++;
    //             rateLimitCount++;
    //             log.error("[THREADPOOL-BULKHEAD] ❌ REJECTED doctorId={} — thread pool full", doctorId);

    //         } catch (ExecutionException e) {
    //             // CompletableFuture.get() wraps exceptions in ExecutionException
    //             Throwable cause = e.getCause();
    //             if (cause instanceof BulkheadFullException) {
    //                 failureCount++;
    //                 rateLimitCount++;
    //                 log.error("[THREADPOOL-BULKHEAD] ❌ REJECTED doctorId={} — thread pool full (unwrapped)", doctorId);
    //             } else {
    //                 failureCount++;
    //                 log.error("[THREADPOOL-BULKHEAD] ERROR doctorId={} : {}", doctorId, cause.getMessage());
    //             }

    //         } catch (RequestNotPermitted e) {
    //             failureCount++;
    //             rateLimitCount++;

    //         } catch (CallNotPermittedException e) {
    //             failureCount++;
    //             log.error("[THREADPOOL-BULKHEAD] Circuit breaker OPEN for doctorId={}", doctorId);

    //         } catch (Exception e) {
    //             failureCount++;
    //             log.error("[THREADPOOL-BULKHEAD] Error fetching doctorId={} : {}", doctorId, e.getMessage());
    //         }
    //     }

    //     hospital.setDoctors(doctors);
    //     log.info("[THREADPOOL-BULKHEAD] Hospital {}: {}/{} fetched, {} rejected",
    //             hospitalId, successCount, doctorIds.size(), rateLimitCount);

    //     if (rateLimitCount > 0 && successCount == 0) {
    //         return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(hospital);
    //     } else if (failureCount > 0 && successCount > 0) {
    //         return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
    //     } else if (successCount == 0 && !doctorIds.isEmpty()) {
    //         return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(hospital);
    //     }
    //     return ResponseEntity.ok(hospital);
    // }

    // 06.TimeLimiter Feign Endpoint
    @GetMapping("/hospitals-time-limiter-feign/{hospitalId}")
    CompletableFuture<ResponseEntity<Hospital>> findAllDoctorsInHospitals_timelimiter(@PathVariable int hospitalId) {
		return CompletableFuture.supplyAsync(() -> {
			return this.getDetails(hospitalId);
		});
	}

    public ResponseEntity<Hospital> getDetails(int hospitalId) {
        log.info("Processing request for hospital ID: {}", hospitalId);
        Hospital hospital = repo.findHospitalById(hospitalId);
        if (hospital == null) {
            log.warn("Hospital not found with ID: {}", hospitalId);
            return ResponseEntity.notFound().build();
        }
        List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
        log.info("Found {} doctor(s) for hospital {}", doctorIds.size(), hospitalId);
        List<Doctor> doctors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        for (Integer doctorId : doctorIds) {
            try {
                Doctor doctor = doctorService.getDoctorWithTimeLimiter(doctorId).join();
                if (doctor != null) {
                    doctors.add(doctor);
                    successCount++;
                } else {
                    failureCount++;
                    log.warn("Doctor {} unavailable (fallback)", doctorId);
                }
            } catch (CallNotPermittedException e) {
                failureCount++;
                log.error("Circuit breaker OPEN - doctor service unavailable");
            } catch (Exception e) {
                failureCount++;
                log.error("Error fetching doctor ID {} : {}", doctorId, e.getMessage());
            }
        }
        hospital.setDoctors(doctors);
        log.info(
                "Hospital {}: {}/{} doctors fetched",
                hospitalId,
                successCount,
                doctorIds.size()
        );
        if (failureCount > 0 && successCount > 0) {
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
        } else if (successCount == 0 && !doctorIds.isEmpty()) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(hospital);
        }
        return ResponseEntity.ok(hospital);
    }
}