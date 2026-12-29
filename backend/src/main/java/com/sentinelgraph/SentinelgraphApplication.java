package com.sentinelgraph;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SentinelgraphApplication {

	public static void main(String[] args) {
		SpringApplication.run(SentinelgraphApplication.class, args);
	}

}
