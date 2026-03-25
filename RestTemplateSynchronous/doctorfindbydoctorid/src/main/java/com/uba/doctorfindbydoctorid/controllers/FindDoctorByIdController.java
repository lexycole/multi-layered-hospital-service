// controllers/FindDoctorByIdController.java
package com.uba.doctorfindbydoctorid.controllers;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uba.doctorfindbydoctorid.pojo.Doctor;
import com.uba.doctorfindbydoctorid.repository.DoctorRepository;

import io.micrometer.core.annotation.Timed;

@RestController
public class FindDoctorByIdController {
	private static final Logger log = LoggerFactory.getLogger(FindDoctorByIdController.class);

	@Autowired
	DoctorRepository repo;

	@Timed(value = "execution.time", description = "Time taken to return Doctor")
	@GetMapping("/doctors/{doctorId}")
	ResponseEntity<Doctor> findDoctorById(@PathVariable int doctorId, @RequestHeader(name = "sort",defaultValue = "all") String sort) {
			log.info("Find Doctor ID - doctorId: {}, sort: {}", doctorId, sort);
			
			Optional<Doctor> optional = repo.findById(doctorId);
			if (optional.isPresent()) {
				
				Doctor doctor = optional.get();
				log.debug("Doctor found: {} with specialization: {}", doctorId, doctor.getSpecialization());
				
				if (sort.equals("all") || doctor.getSpecialization().equals(sort)) {
					log.info("Returning doctor with specialization matching sort: {}", sort);
					return new ResponseEntity<Doctor>(doctor, HttpStatus.OK);
				} else {
					log.info("Doctor specialization {} does not match sort {}", doctor.getSpecialization(), sort);
				}
			} else {
				log.warn("Doctor not found with ID: {}", doctorId);
			}
		
			log.info("No content returned for doctorId: {}, sort: {}", doctorId, sort);
			return new ResponseEntity<Doctor>(HttpStatus.NO_CONTENT);
		}
	
	//added for routing purpose 
	@GetMapping("/doctors-values/{doctorId}")
	ResponseEntity<Doctor> findDoctorById(@PathVariable int doctorId, @RequestParam String value, @RequestHeader(name = "sort",defaultValue = "all") String sort) {
		System.out.println("Find Doctor ID - sort:" + sort);
		System.out.println("Find Doctor ID - value:" + value);
		Optional<Doctor> optional = repo.findById(doctorId);
		if (optional.isPresent()) {
			Doctor doctor = optional.get();
			if (sort.equals("all") || doctor.getSpecialization().equals(sort))
				return new ResponseEntity<Doctor>(doctor, HttpStatus.OK);
		}

		return new ResponseEntity<Doctor>(HttpStatus.NO_CONTENT);
	}

}

