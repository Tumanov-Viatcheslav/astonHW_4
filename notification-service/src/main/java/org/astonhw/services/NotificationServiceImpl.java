package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;
import org.astonhw.common.dto.UserOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final EmailService emailService;

    public NotificationServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Kafka listener
     *
     * @param userEvent {@inheritDoc}
     */
    @KafkaListener(
            topics = "${app.kafka.topics.user-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @Override
    public void sendNotification(UserEvent userEvent) {
        logger.info("Received user event: {}", userEvent.toString());
        switch (userEvent.operation()) {
            case UserOperation.CREATED -> emailService.sendCreatedUserEmail(userEvent.email());
            case UserOperation.DELETED -> emailService.sendDeletedUserEmail(userEvent.email());
            case null -> logger.warn("Null operation");
            default -> logger.warn("Unknown operation: {}", userEvent.operation());
        }
    }
}
