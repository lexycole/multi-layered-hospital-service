// application/DoctorfindbydoctoridApplication.java
package com.uba.doctorfindbydoctorid;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;

@SpringBootApplication
public class DoctorfindbydoctoridApplication implements ApplicationRunner {

	public static void main(String[] args) {
		SpringApplication.run(DoctorfindbydoctoridApplication.class, args);
	}

	@Override
		public void run(ApplicationArguments args) throws Exception {
			System.out.println("Displaying the command line arguments");
		for (String arg : args.getOptionNames()) {
			System.out.println(arg);
		}
		System.out.println(args.getOptionValues("application.name"));
		System.out.println(args.getOptionValues("server.port"));
		}
	
	@Bean
	public TimedAspect timedAspect(MeterRegistry registry) {
	    return new TimedAspect(registry);
	}
}
