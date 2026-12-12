package org.astonhw.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.astonhw.common.dto.UserEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka producer config for handling user events
 */
@Configuration
public class KafkaUserEventProducerConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    @Value("${app.kafka.topics.user-events-topic}")
    private String topicName;
    @Value("3")
    private int partitionCount;
    @Value("1")
    private int replicaCount;

    /**
     * Generates Kafka producer factory for {@link UserEvent}
     *
     * @return configured instance of {@link DefaultKafkaProducerFactory}
     */
    @Bean
    public ProducerFactory<String, UserEvent> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(config);
    }

    /**
     * Generates Kafka template for {@link UserEvent}
     *
     * @param producerFactory
     * @return instance of {@link KafkaTemplate}
     */
    @Bean
    @Primary
    public KafkaTemplate<String, UserEvent> kafkaTemplateEvent(ProducerFactory<String, UserEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    /**
     * Builds new topic
     *
     * @return instance of {@link NewTopic}
     */
    @Bean
    public NewTopic userEventTopic() {
        return TopicBuilder.name(topicName)
                .partitions(partitionCount)
                .replicas(replicaCount)
                .build();
    }
}
