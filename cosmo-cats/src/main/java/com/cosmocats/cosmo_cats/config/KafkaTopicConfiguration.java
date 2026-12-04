package com.cosmocats.cosmo_cats.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {

    @Bean
    public NewTopic orderPlacedTopic(@Value("${app.kafka.topics.order-placed}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}