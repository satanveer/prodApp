package com.productiveflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableMongoAuditing
@EnableAsync
@ComponentScan(basePackages = "com.productiveflow")
public class ProductiveFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductiveFlowApplication.class, args);
    }
}
