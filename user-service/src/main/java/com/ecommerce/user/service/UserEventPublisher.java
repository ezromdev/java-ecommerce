package com.ecommerce.user.service;

import com.ecommerce.user.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(UserEventPublisher.class);
    
    private final RabbitTemplate rabbitTemplate;
    
    // Exchange and routing keys
    private static final String USER_EXCHANGE = "user.exchange";
    private static final String USER_CREATED_ROUTING_KEY = "user.created";
    private static final String USER_UPDATED_ROUTING_KEY = "user.updated";
    private static final String USER_DELETED_ROUTING_KEY = "user.deleted";

    @Autowired
    public UserEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserCreated(User user) {
        try {
            UserEvent event = new UserEvent("USER_CREATED", user.getId(), user.getUsername(), user.getEmail());
            rabbitTemplate.convertAndSend(USER_EXCHANGE, USER_CREATED_ROUTING_KEY, event);
            logger.info("Published USER_CREATED event for user: {}", user.getId());
        } catch (Exception e) {
            logger.error("Failed to publish USER_CREATED event for user: {}", user.getId(), e);
        }
    }

    public void publishUserUpdated(User user) {
        try {
            UserEvent event = new UserEvent("USER_UPDATED", user.getId(), user.getUsername(), user.getEmail());
            rabbitTemplate.convertAndSend(USER_EXCHANGE, USER_UPDATED_ROUTING_KEY, event);
            logger.info("Published USER_UPDATED event for user: {}", user.getId());
        } catch (Exception e) {
            logger.error("Failed to publish USER_UPDATED event for user: {}", user.getId(), e);
        }
    }

    public void publishUserDeleted(User user) {
        try {
            UserEvent event = new UserEvent("USER_DELETED", user.getId(), user.getUsername(), user.getEmail());
            rabbitTemplate.convertAndSend(USER_EXCHANGE, USER_DELETED_ROUTING_KEY, event);
            logger.info("Published USER_DELETED event for user: {}", user.getId());
        } catch (Exception e) {
            logger.error("Failed to publish USER_DELETED event for user: {}", user.getId(), e);
        }
    }

    public static class UserEvent {
        private String eventType;
        private String userId;
        private String username;
        private String email;
        private java.time.LocalDateTime timestamp;

        public UserEvent() {
            this.timestamp = java.time.LocalDateTime.now();
        }

        public UserEvent(String eventType, String userId, String username, String email) {
            this();
            this.eventType = eventType;
            this.userId = userId;
            this.username = username;
            this.email = email;
        }

        // Getters and Setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}