package com.pulse.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiApplication {

	public static void main(String[] args) {
		System.out.println(
				"Application JVM timezone: "
						+ java.time.ZoneId.systemDefault()
		);

		SpringApplication.run(ApiApplication.class, args);
	}

}
