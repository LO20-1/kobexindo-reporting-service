package io.lacak.kobexindoreportingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@SpringBootApplication
public class KobexindoReportingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(KobexindoReportingServiceApplication.class, args);
	}

}
