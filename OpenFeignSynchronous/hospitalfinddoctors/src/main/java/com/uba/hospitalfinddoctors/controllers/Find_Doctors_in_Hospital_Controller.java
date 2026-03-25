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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.env.Environment;

import com.uba.hospitalfinddoctors.feign.Hospital_Doctor_Feign;
import com.uba.hospitalfinddoctors.pojos.Doctor;
import com.uba.hospitalfinddoctors.pojos.Hospital;
import com.uba.hospitalfinddoctors.repo.HospitalRepository;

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
	// Without interservice communication
	// @GetMapping("/hospitals/{hospitalId}")
	// ResponseEntity<Hospital> findAllDoctorsInHospitals(@PathVariable int hospitalId) {
	// 	log.info("Find Hospital ID - hospitalId: {}", hospitalId);

	// 	List<Doctor> doctors = new ArrayList<>();
	// 	Hospital hospital = repo.findHospitalById(hospitalId);
	// 	if (hospital != null) {
	// 		List<Integer> doctor_ids = repo.findDoctorIds(hospitalId);
	// 		for (int i = 0; i < doctor_ids.size(); i++) {
	// 			for (Doctor d : doctors_received) {
	// 				if (d.getDoctorId() == doctor_ids.get(i)) {
	// 					doctors.add(d);
	// 				}
	// 			}
	// 		}
	// 		hospital.setDoctors(doctors);
	// 		return new ResponseEntity<Hospital>(hospital, HttpStatus.OK);
	// 	} else {
	// 		log.warn("Hospital not found with ID: {}", hospitalId);
	// 		return new ResponseEntity<Hospital>(HttpStatus.NO_CONTENT);
	// 	}
	// }

// 01. With interservice communication via rest-template synchronous.
	// @GetMapping("/hospitals/{hospitalId}")
	// ResponseEntity<Hospital> findAllDoctorsInHospitals(@PathVariable int hospitalId) {
	// 	List<Doctor> doctors = new ArrayList<>();
	// 	Hospital hospital = repo.findHospitalById(hospitalId);
	// 	if (hospital != null) {
	// 		List<Integer> doctor_ids = repo.findDoctorIds(hospitalId);
	// 		RestTemplate restTemplate = new RestTemplate();
	// 		for (int i = 0; i < doctor_ids.size(); i++) {

	// 			ResponseEntity<Doctor> entity = restTemplate.getForEntity("http://doctorfindid:8085/api/doctors/{doctorId}",
	// 					Doctor.class, doctor_ids.get(i));
	// 			if (entity.getStatusCode().equals(HttpStatus.OK)) {
	// 				doctors.add(entity.getBody());
	// 			}
	// 		}
	// 		hospital.setDoctors(doctors);
	// 		return new ResponseEntity<Hospital>(hospital, HttpStatus.OK);
	// 	}
	// 	return new ResponseEntity<Hospital>(HttpStatus.NO_CONTENT);
	// }

	// @Autowired
	// RestTemplate restTemplate;

// 02. With interservice communication via rest-template synchronous.
	// @GetMapping("/hospitals-balanced/{hospitalId}")
	// ResponseEntity<Hospital> findAllDoctorsInHospitals_loadBalanced(@PathVariable int hospitalId) {
	// 	log.info("Hospital Balanced for Find Hospital ID - hospitalId: {}", hospitalId);
	// 	List<Doctor> doctors = new ArrayList<>();
	// 	Hospital hospital = repo.findHospitalById(hospitalId);
	// 	if (hospital != null) {
	// 		log.info("Found hospital with ID: {}, retrieving doctors", hospitalId);
	// 		List<Integer> doctor_ids = repo.findDoctorIds(hospitalId);
	// 		log.info("Doctor IDs found: {}", doctor_ids);
			
	// 		for (int i = 0; i < doctor_ids.size(); i++) {
	// 			log.info("Attempting to fetch doctor with ID: {} from doctorfindid service", doctor_ids.get(i));
				
	// 			try {
	// 				ResponseEntity<Doctor> entity = restTemplate.getForEntity("http://doctorfindid:8085/api/doctors/{doctorId}", Doctor.class, doctor_ids.get(i));
	// 				log.info("Response status from doctor service: {}", entity.getStatusCode());
					
	// 				if (entity.getStatusCode().equals(HttpStatus.OK)) {
	// 					Doctor doctor = entity.getBody();
	// 					log.info("Successfully retrieved doctor: {}", doctor);
	// 					doctors.add(doctor);
	// 				} else {
	// 					log.warn("Non-OK response for doctor ID {}: {}", doctor_ids.get(i), entity.getStatusCode());
	// 				}
	// 			} catch (Exception e) {
	// 				log.error("Error fetching doctor with ID {}: {}", doctor_ids.get(i), e.getMessage());
	// 			}
	// 		}
			
	// 		hospital.setDoctors(doctors);
	// 		log.info("Total doctors added to hospital {}: {}", hospitalId, doctors.size());
	// 		return new ResponseEntity<Hospital>(hospital, HttpStatus.OK);
	// 	} else {
	// 		log.warn("Hospital not found with ID: {}", hospitalId);
	// 		return new ResponseEntity<Hospital>(HttpStatus.NO_CONTENT);
	// 	}
	// }

// 03. Shifting from RestTemplate to Feign Client
	@Autowired
	Hospital_Doctor_Feign feign_client;

	@Autowired
	Environment env;

	@GetMapping("/hospitals-feign/{hospitalId}")
	ResponseEntity<Hospital> findAllDoctorsInHospitals_feign(@PathVariable int hospitalId) {
		List<Doctor> doctors = new ArrayList<>();
		Hospital hospital = repo.findHospitalById(hospitalId);
		if (hospital != null) {
			log.info("Found hospital with ID: {}, retrieving doctors for feign", hospitalId);
			List<Integer> doctor_ids = repo.findDoctorIds(hospitalId);
			log.info("Doctor IDs found for feign: {}", doctor_ids);
			for (int i = 0; i < doctor_ids.size(); i++) {
				log.info("Attempting to fetch doctor with ID: {} from doctorfindid service for feign", doctor_ids.get(i));
				try {
					ResponseEntity<Doctor> entity = feign_client.searchDoctorById(doctor_ids.get(i));
					if (entity.getStatusCode().equals(HttpStatus.OK)) {
						doctors.add(entity.getBody());
						log.info("Load balanced feign", env.getProperty("loadbalancer.client.name"));
					} else {
						log.error("Non-OK response for doctor ID for feign {}: {}", doctor_ids.get(i), entity.getStatusCode());
					}
				} catch (Exception e) {
					log.error("Error fetching doctor with ID for feign {}: {}", doctor_ids.get(i), e.getMessage());
				}
			}

			hospital.setDoctors(doctors);
			log.info("Total doctors added to hospital {}: {}", hospitalId, doctors.size());
			return new ResponseEntity<Hospital>(hospital, HttpStatus.OK);
		} else {
			log.warn("Hospital not found with ID: {}", hospitalId);
			return new ResponseEntity<Hospital>(HttpStatus.NO_CONTENT);
		}
	}

}
