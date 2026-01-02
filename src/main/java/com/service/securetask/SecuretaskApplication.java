package com.service.securetask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan(basePackages = {"com.service.securetask", "com.serviceframework.config"})
@SpringBootApplication
public class SecuretaskApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecuretaskApplication.class, args);
	}

}
