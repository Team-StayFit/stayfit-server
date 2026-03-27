package com.stayfit.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class StayfitServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(StayfitServerApplication.class, args);
	}

}
