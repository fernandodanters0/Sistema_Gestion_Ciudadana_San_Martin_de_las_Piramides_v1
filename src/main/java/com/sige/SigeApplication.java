package com.sige;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.sige")
public class SigeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SigeApplication.class, args);
    }
}