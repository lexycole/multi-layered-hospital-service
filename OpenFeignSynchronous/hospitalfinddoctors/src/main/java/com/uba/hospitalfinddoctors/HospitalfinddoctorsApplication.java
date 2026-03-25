// Main App
package com.uba.hospitalfinddoctors;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.uba.hospitalfinddoctors")
public class HospitalfinddoctorsApplication {

	public static void main(String[] args) {
		SpringApplication.run(HospitalfinddoctorsApplication.class, args);
	}

}
