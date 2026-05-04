package com.order.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class OrderTrackingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderTrackingSystemApplication.class, args);
	}

}
