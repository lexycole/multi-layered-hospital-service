package com.uba.securityproviderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.uba.securityproviderservice")
public class SecurityproviderserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurityproviderserviceApplication.class, args);
	}

}
