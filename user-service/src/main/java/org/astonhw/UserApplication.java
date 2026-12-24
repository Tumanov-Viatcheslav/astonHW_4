package org.astonhw;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Main entry point for the user-service module
 */
@SpringBootApplication
@EnableDiscoveryClient
public class UserApplication {

    private static final Logger logger = LoggerFactory.getLogger(UserApplication.class);

    public static void main(String[] args) {
        logger.info("============Launching user-service...==========");
        SpringApplication.run(UserApplication.class, args);
        logger.info("============User-service closed==========");
    }
}