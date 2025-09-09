package com.ecommerce.order.client;

import com.ecommerce.order.client.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class UserServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceClient.class);
    
    private final WebClient webClient;
    private final String userServiceUrl;

    public UserServiceClient(WebClient.Builder webClientBuilder,
                           @Value("${services.user-service.url:http://localhost:8081}") String userServiceUrl) {
        this.userServiceUrl = userServiceUrl;
        this.webClient = webClientBuilder.baseUrl(userServiceUrl).build();
    }

    public UserDto getUserById(String userId) {
        try {
            logger.info("Fetching user with id: {} from {}", userId, userServiceUrl);
            
            UserDto user = webClient.get()
                .uri("/api/users/{id}", userId)
                .retrieve()
                .bodyToMono(UserDto.class)
                .block();
                
            logger.info("Successfully fetched user: {}", userId);
            return user;
            
        } catch (WebClientResponseException.NotFound e) {
            logger.warn("User not found: {}", userId);
            return null;
        } catch (Exception e) {
            logger.error("Error fetching user: {}", userId, e);
            throw new RuntimeException("Failed to fetch user: " + userId, e);
        }
    }

    public boolean userExists(String userId) {
        try {
            UserDto user = getUserById(userId);
            return user != null;
        } catch (Exception e) {
            logger.error("Error checking if user exists: {}", userId, e);
            return false;
        }
    }
}