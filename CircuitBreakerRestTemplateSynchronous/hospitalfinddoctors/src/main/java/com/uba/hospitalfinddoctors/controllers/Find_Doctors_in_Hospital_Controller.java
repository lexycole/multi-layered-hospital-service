// controllers/Find_Doctors_in_Hospital_Controller.java
package com.uba.hospitalfinddoctors.controllers;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.uba.hospitalfinddoctors.pojos.Doctor;
import com.uba.hospitalfinddoctors.pojos.Hospital;
import com.uba.hospitalfinddoctors.repo.HospitalRepository;
import com.uba.hospitalfinddoctors.services.DoctorService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;


@RestController
public class Find_Doctors_in_Hospital_Controller {
	private static final Logger log = LoggerFactory.getLogger(Find_Doctors_in_Hospital_Controller.class);

	@Autowired
	HospitalRepository repo;

	List<Doctor> doctors_received = new ArrayList<>();

	@Bean
	public Consumer<Doctor> readDoctors() {
		System.out.println("***********received doctor details**********");

		return (doctor) -> {
			doctors_received.add(doctor);
			System.out.println("Consumer Received : " + doctor);
		};
	}

	@Autowired
	private DoctorService doctorService;

	@GetMapping("/hospitals-circuit-breaker/{hospitalId}")
	ResponseEntity<Hospital> findAllDoctorsInHospitals_cricuitBreaker(@PathVariable int hospitalId) {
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
				Doctor doctor = doctorService.getDoctorWithCircuitBreaker(doctorId);
				if (doctor != null) {
					doctors.add(doctor);
					successCount++;
				} else {
					failureCount++;
					log.warn("Doctor ID {} unavailable (fallback)", doctorId);
				}
			} catch (CallNotPermittedException e) {
				failureCount++;
				log.error("Circuit breaker OPEN - cannot fetch doctor ID: {}", doctorId);
			} catch (Exception e) {
				failureCount++;
				log.error("Error fetching doctor ID {}: {}", doctorId, e.getMessage());
			}
		}
		
		hospital.setDoctors(doctors);
		
		log.info("Hospital {}: Fetched {}/{} doctors successfully", 
				hospitalId, successCount, doctorIds.size());
		if (failureCount > 0 && successCount > 0) {
			return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(hospital);
		} else if (successCount == 0 && !doctorIds.isEmpty()) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(hospital);
		}	
		return ResponseEntity.ok(hospital);
	}
}
