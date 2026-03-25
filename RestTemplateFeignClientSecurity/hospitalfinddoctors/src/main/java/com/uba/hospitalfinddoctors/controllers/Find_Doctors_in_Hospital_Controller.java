package com.uba.hospitalfinddoctors.controllers;

import java.util.*;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.uba.hospitalfinddoctors.pojos.Doctor;
import com.uba.hospitalfinddoctors.pojos.Hospital;
import com.uba.hospitalfinddoctors.repo.HospitalRepository;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

@RestController
public class Find_Doctors_in_Hospital_Controller {

    private static final Logger log = LoggerFactory.getLogger(Find_Doctors_in_Hospital_Controller.class);

    @Autowired
    HospitalRepository repo;

    @Autowired
    RestTemplate restTemplate;

    List<Doctor> doctors_received = new ArrayList<>();

    @Bean
    public Consumer<Doctor> readDoctors() {
        return (doctor) -> doctors_received.add(doctor);
    }

    @GetMapping("/hospitals-security/{hospitalId}")
    ResponseEntity<Hospital> findAllDoctorsInHospitals_security(
            @PathVariable int hospitalId,
            @RequestHeader("Authorization") String authorizationHeader) {

        log.info(">>> INCOMING REQUEST from gateway: GET /hospitals-security/{}", hospitalId);
        log.debug(">>> Authorization header received: {}", authorizationHeader.substring(0, Math.min(30, authorizationHeader.length())) + "...");

        Hospital hospital = repo.findHospitalById(hospitalId);
        if (hospital == null) {
            log.warn(">>> Hospital not found for id: {}", hospitalId);
            return ResponseEntity.notFound().build();
        }

        List<Integer> doctorIds = repo.findDoctorIds(hospitalId);
        log.info(">>> Found {} doctor(s) linked to hospital {}", doctorIds.size(), hospitalId);
        List<Doctor> doctors = new ArrayList<>();

        int success = 0, fail = 0;

        for (Integer doctorId : doctorIds) {
            try {
                log.info(">>> Calling securityproviderservice for doctorId: {}", doctorId);
                HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", authorizationHeader);
                HttpEntity<?> entity = new HttpEntity<>(headers);

                ResponseEntity<Doctor> response = restTemplate.exchange(
                        "http://securityproviderservice:8090/api/doctors/{id}",
                        HttpMethod.GET,
                        entity,
                        Doctor.class,
                        doctorId
                );

                log.info(">>> Response from securityproviderservice for doctorId {}: {}", doctorId, response.getStatusCode());

                if (response.getStatusCode() == HttpStatus.OK) {
                    doctors.add(response.getBody());
                    success++;
                } else {
                    log.warn(">>> Non-OK response for doctorId {}: {}", doctorId, response.getStatusCode());
                    fail++;
                }

            } catch (CallNotPermittedException e) {
                log.error(">>> Circuit breaker OPEN for doctorId {}: {}", doctorId, e.getMessage());
                fail++;
            } catch (Exception e) {
                log.error(">>> Failed to fetch doctorId {}: {}", doctorId, e.getMessage());
                fail++;
            }
        }

        hospital.setDoctors(doctors);

        log.info(">>> RESULT for hospital {}: success={}, fail={}", hospitalId, success, fail);

        if (fail > 0 && success > 0) {
            log.warn(">>> Returning PARTIAL_CONTENT for hospital {}", hospitalId);
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
        }

        if (success == 0 && !doctorIds.isEmpty()) {
            log.error(">>> Returning SERVICE_UNAVAILABLE for hospital {} - all doctor calls failed", hospitalId);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(hospital);
        }

        log.info(">>> Returning 200 OK for hospital {}", hospitalId);
        return ResponseEntity.ok(hospital);
    }
}