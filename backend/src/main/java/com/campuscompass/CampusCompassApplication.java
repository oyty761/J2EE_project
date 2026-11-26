package com.campuscompass;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campuscompass.mapper")
public class CampusCompassApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusCompassApplication.class, args);
    }
}
