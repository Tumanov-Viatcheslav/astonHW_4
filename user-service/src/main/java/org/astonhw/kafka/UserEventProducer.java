package org.astonhw.kafka;

import org.astonhw.common.dto.UserEvent;
import org.astonhw.common.dto.UserOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

import java.util.Map;

/**
 * Kafka producer for user events
 */
@Service
public class UserEventProducer {
    @Value("${app.kafka.topics.user-events-topic}")
    private String topicName;

    private static final Logger logger = LoggerFactory.getLogger(UserEventProducer.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final Map<UserOperation, Integer> partitionMapOperation;

    public UserEventProducer(KafkaTemplate<String, UserEvent> kafkaTemplate, Map<UserOperation, Integer> partitionMapOperation) {
        this.kafkaTemplate = kafkaTemplate;
        this.partitionMapOperation = partitionMapOperation;
    }

    /**
     * Builds message of user event, sends it to Kafka and handles acknowledgement
     *
     * @param userEvent
     */
    public void sendUserEvent(UserEvent userEvent) {
        Integer partition = partitionMapOperation.get(userEvent.operation());

        Message<UserEvent> message = MessageBuilder.withPayload(userEvent)
                .setHeader(KafkaHeaders.TOPIC, topicName)
                .setHeader(KafkaHeaders.PARTITION, partition)
                .setHeader(MessageHeaders.CONTENT_TYPE, MimeTypeUtils.APPLICATION_JSON)
                .build();

        kafkaTemplate.send(message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("Message sent: {} on partition {} with offset {}",
                                userEvent,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().hasOffset()
                        );
                    }
                    else {
                        logger.info("Unable to send message {} due to {}",
                                userEvent,
                                ex.getLocalizedMessage()
                        );
                    }
                });
    }
}
