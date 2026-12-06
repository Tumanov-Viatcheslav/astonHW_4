package org.astonhw.kafka;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.astonhw.common.dto.UserEvent;
import org.astonhw.common.dto.UserOperation;
import org.astonhw.configs.KafkaUserEventProducerConfig;
import org.astonhw.repositories.UserRepository;
import org.astonhw.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(
        classes = {
                UserEventProducer.class,
                KafkaUserEventProducerConfig.class
        }
)
@EmbeddedKafka(
        partitions = 3,
        topics = "user-events",
        brokerProperties = {
                "auto.create.topics.enable=true"
        }
)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class UserEventProducerTest {
    @Autowired
    UserEventProducer producer;
    @Autowired
    EmbeddedKafkaBroker broker;

    @MockitoBean
    UserRepository userRepository;

    @MockitoBean
    UserService userService;

    @Test
    @DisplayName("sendUserEvent, message in topic user-events")
    void sendUserEvent_producesMessage() {
        Map<String, Object> config = KafkaTestUtils.consumerProps(broker, "test-group", true);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JacksonJsonDeserializer.class);
        config.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "org.astonhw.common.dto");
        config.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, UserEvent.class.getName());
        config.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        try (Consumer<String, UserEvent> consumer = new DefaultKafkaConsumerFactory<String, UserEvent>(config)
                .createConsumer()) {
            broker.consumeFromAnEmbeddedTopic(consumer, "user-events");

            producer.sendUserEvent(UserEvent.created("valid@email.com"));

            ConsumerRecords<String, UserEvent> records =
                    KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(5));

            assertThat(records.count()).isEqualTo(1);
            UserEvent event = records.iterator().next().value();
            assertThat(event.operation()).isEqualTo(UserOperation.CREATED);
            assertThat(event.email()).isEqualTo("valid@email.com");
        }
    }
}
