package com.bridgeflow.poc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BridgeFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(BridgeFlowApplication.class, args);
    }
}
