package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FirstspringbootprojectApplication {

	public static void main(String[] args) {
		SpringApplication.run(FirstspringbootprojectApplication.class, args);
        System.out.println("sangu");
	}
}
