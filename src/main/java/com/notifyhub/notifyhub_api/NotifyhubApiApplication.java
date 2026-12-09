package com.notifyhub.notifyhub_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NotifyhubApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotifyhubApiApplication.class, args);
	}

}
