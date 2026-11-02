package com.right3;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.right3.mapper")
public class Right3Application {

    public static void main(String[] args) {
        SpringApplication.run(Right3Application.class, args);
    }
}
