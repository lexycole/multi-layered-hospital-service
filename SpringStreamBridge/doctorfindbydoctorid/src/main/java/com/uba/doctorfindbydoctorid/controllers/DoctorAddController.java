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
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.uba.doctorfindbydoctorid.dao.DoctorDAO;
import com.uba.doctorfindbydoctorid.exceptions.DoctorAlreadyExistsException;
import com.uba.doctorfindbydoctorid.pojo.Doctor;
import io.micrometer.core.annotation.Timed;

@RestController
public class DoctorAddController {
	private static final Logger log = LoggerFactory.getLogger(DoctorAddController.class);

	@Autowired
	StreamBridge bridge;

	@Autowired
	DoctorDAO doctorDAO;

	@Timed(value = "execution.time", description = "Time taken to write Doctor")
	@PostMapping(path = "/doctors", consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
	public ResponseEntity<Doctor> createNewDoctorRecord(@RequestBody Doctor doctor) throws DoctorAlreadyExistsException {
		log.info("Creating new doctor record - Doctor details: {}", doctor);
		
		try {
			// logic to add record in table will go here
			int added = 0;
			
			log.debug("Attempting to add doctor to database: {}", doctor);
			added = doctorDAO.addDoctor(doctor);
			log.debug("Doctor add operation result - rows affected: {}", added);
			
			if (added == 1) {
				log.info("Doctor record successfully added to database");
				
				try {
					boolean isPublished = bridge.send("doctorSupplier-out-0", 
						MessageBuilder.withPayload(doctor).build());
					log.info("Message published to broker - Success: {}", isPublished);
					
					if (!isPublished) {
						log.warn("Doctor record saved but message publication failed");
					}
				} catch (Exception e) {
					log.error("Failed to publish message to broker. Error: {}", e.getMessage(), e);
				}
				
				log.info("Successfully created doctor record");
				return new ResponseEntity<Doctor>(doctor, HttpStatusCode.valueOf(201));
			} else {
				log.warn("Failed to add doctor record - No rows affected. Doctor details: {}", doctor);
				return new ResponseEntity<Doctor>(HttpStatusCode.valueOf(204));
			}
			
		} catch (DoctorAlreadyExistsException e) {
			log.error("Doctor already exists in database: {}", e.getMessage());
			throw e;
			
		} catch (Exception e) {
			log.error("Unexpected error while creating doctor record: {}", e.getMessage(), e);
			return new ResponseEntity<Doctor>(HttpStatusCode.valueOf(500));
		}
	}
}

