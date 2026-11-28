package com.ecom.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderApplication {

	public static void main(String[] args) {
        System.out.println(
                "JVM TimeZone: " +
                        java.util.TimeZone.getDefault().getID()
        );
        SpringApplication.run(OrderApplication.class, args);
	}

}
