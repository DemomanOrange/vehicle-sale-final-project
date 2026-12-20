package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class DemoApp {
    public static void main(String[] args) {
        SpringApplication.run(DemoApp.class, args);
    }
}



//http://localhost:8080/api/vehicles
//http://localhost:8080/api/vehicles/2
//http://localhost:8080/api/vehicles/999

//http://localhost:8080/swagger-ui/index.html

//http://localhost:8080/
//http://localhost:8080/swagger-ui/index.html#/
//jdbc:h2:mem:vehicleDB