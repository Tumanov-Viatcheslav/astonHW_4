package org.astonhw;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the notification-service module
 */
@SpringBootApplication
public class NotificationApplication {

    private static final Logger logger = LoggerFactory.getLogger(NotificationApplication.class);

    public static void main(String[] args) {
        logger.info("============Launching notification-service...==========");
        SpringApplication.run(NotificationApplication.class, args);
        logger.info("============Notification-service closed==========");
    }
}