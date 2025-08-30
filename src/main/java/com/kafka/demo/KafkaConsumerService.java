package com.kafka.demo;

import org.apache.kafka.common.errors.TopicAuthorizationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    // Inject topic and group ID from properties
    @Value("${app.kafka.topic}")
    private String topic;

    @Value("${app.kafka.consumer.group.id}")
    private String groupId;

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "${app.kafka.consumer.group.id}")
    public void consumeMessage(String message) {

        try {
            System.out.println("Consumed from " + topic + ": " + message);
        } catch (TopicAuthorizationException e) {
            System.err.println("No permission to read topic: " + e.getMessage());
        }
        
    }
}
