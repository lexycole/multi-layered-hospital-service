// feign/Hospital_Doctor_Feign.java
package com.uba.hospitalfinddoctors.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.uba.hospitalfinddoctors.pojos.Doctor;

@FeignClient(name="doctorfindbydoctorid", url="http://doctorfindid:8085", fallback = FeignClient_FallBack.class)
public interface Hospital_Doctor_Feign {

	@GetMapping("/api/doctors/{doctorId}")
	ResponseEntity<Doctor> searchDoctorById(@PathVariable("doctorId")int doctorId);
}
