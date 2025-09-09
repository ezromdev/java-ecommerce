package com.ecommerce.order.client;

import com.ecommerce.order.client.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class ProductServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceClient.class);
    
    private final WebClient webClient;
    private final String productServiceUrl;

    public ProductServiceClient(WebClient.Builder webClientBuilder,
                              @Value("${services.product-service.url:http://localhost:8082}") String productServiceUrl) {
        this.productServiceUrl = productServiceUrl;
        this.webClient = webClientBuilder.baseUrl(productServiceUrl).build();
    }

    public ProductDto getProductById(String productId) {
        try {
            logger.info("Fetching product with id: {} from {}", productId, productServiceUrl);
            
            ProductDto product = webClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .block();
                
            logger.info("Successfully fetched product: {}", productId);
            return product;
            
        } catch (WebClientResponseException.NotFound e) {
            logger.warn("Product not found: {}", productId);
            return null;
        } catch (Exception e) {
            logger.error("Error fetching product: {}", productId, e);
            throw new RuntimeException("Failed to fetch product: " + productId, e);
        }
    }

    public void reserveStock(String productId, Integer quantity) {
        try {
            logger.info("Reserving {} units of product: {}", quantity, productId);
            
            webClient.post()
                .uri("/api/products/{id}/reserve?quantity={quantity}", productId, quantity)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
                
            logger.info("Successfully reserved {} units of product: {}", quantity, productId);
            
        } catch (WebClientResponseException e) {
            logger.error("Error reserving stock for product: {} - Status: {}, Body: {}", 
                productId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to reserve stock for product: " + productId, e);
        } catch (Exception e) {
            logger.error("Error reserving stock for product: {}", productId, e);
            throw new RuntimeException("Failed to reserve stock for product: " + productId, e);
        }
    }

    public void releaseStock(String productId, Integer quantity) {
        try {
            logger.info("Releasing {} units of product: {}", quantity, productId);
            
            webClient.post()
                .uri("/api/products/{id}/release?quantity={quantity}", productId, quantity)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
                
            logger.info("Successfully released {} units of product: {}", quantity, productId);
            
        } catch (WebClientResponseException e) {
            logger.error("Error releasing stock for product: {} - Status: {}, Body: {}", 
                productId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to release stock for product: " + productId, e);
        } catch (Exception e) {
            logger.error("Error releasing stock for product: {}", productId, e);
            throw new RuntimeException("Failed to release stock for product: " + productId, e);
        }
    }
}