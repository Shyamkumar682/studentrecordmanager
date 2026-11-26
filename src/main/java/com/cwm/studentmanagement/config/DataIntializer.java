package com.cwm.studentmanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cwm.studentmanagement.service.impl.DataSeedService;

@Configuration
public class DataIntializer {

	@Bean
	CommandLineRunner loadSampleData(DataSeedService dataSeedService) {
		return args -> dataSeedService.seedAll();
	}

}
