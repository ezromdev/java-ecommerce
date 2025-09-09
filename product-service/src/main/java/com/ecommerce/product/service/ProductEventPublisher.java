package com.ecommerce.product.service;

import com.ecommerce.product.domain.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventPublisher.class);
    
    private final RabbitTemplate rabbitTemplate;
    
    // Exchange and routing keys
    private static final String PRODUCT_EXCHANGE = "product.exchange";
    private static final String PRODUCT_CREATED_ROUTING_KEY = "product.created";
    private static final String PRODUCT_UPDATED_ROUTING_KEY = "product.updated";
    private static final String PRODUCT_DELETED_ROUTING_KEY = "product.deleted";
    private static final String STOCK_UPDATED_ROUTING_KEY = "stock.updated";
    private static final String STOCK_RESERVED_ROUTING_KEY = "stock.reserved";
    private static final String STOCK_RELEASED_ROUTING_KEY = "stock.released";

    @Autowired
    public ProductEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishProductCreated(Product product) {
        try {
            ProductEvent event = new ProductEvent("PRODUCT_CREATED", product);
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, PRODUCT_CREATED_ROUTING_KEY, event);
            logger.info("Published PRODUCT_CREATED event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish PRODUCT_CREATED event for product: {}", product.getId(), e);
        }
    }

    public void publishProductUpdated(Product product) {
        try {
            ProductEvent event = new ProductEvent("PRODUCT_UPDATED", product);
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, PRODUCT_UPDATED_ROUTING_KEY, event);
            logger.info("Published PRODUCT_UPDATED event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish PRODUCT_UPDATED event for product: {}", product.getId(), e);
        }
    }

    public void publishProductDeleted(Product product) {
        try {
            ProductEvent event = new ProductEvent("PRODUCT_DELETED", product);
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, PRODUCT_DELETED_ROUTING_KEY, event);
            logger.info("Published PRODUCT_DELETED event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish PRODUCT_DELETED event for product: {}", product.getId(), e);
        }
    }

    public void publishStockUpdated(Product product) {
        try {
            StockEvent event = new StockEvent("STOCK_UPDATED", product.getId(), product.getStockQuantity());
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, STOCK_UPDATED_ROUTING_KEY, event);
            logger.info("Published STOCK_UPDATED event for product: {} with quantity: {}", 
                product.getId(), product.getStockQuantity());
        } catch (Exception e) {
            logger.error("Failed to publish STOCK_UPDATED event for product: {}", product.getId(), e);
        }
    }

    public void publishStockReserved(Product product, Integer reservedQuantity) {
        try {
            StockEvent event = new StockEvent("STOCK_RESERVED", product.getId(), reservedQuantity);
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, STOCK_RESERVED_ROUTING_KEY, event);
            logger.info("Published STOCK_RESERVED event for product: {} with quantity: {}", 
                product.getId(), reservedQuantity);
        } catch (Exception e) {
            logger.error("Failed to publish STOCK_RESERVED event for product: {}", product.getId(), e);
        }
    }

    public void publishStockReleased(Product product, Integer releasedQuantity) {
        try {
            StockEvent event = new StockEvent("STOCK_RELEASED", product.getId(), releasedQuantity);
            rabbitTemplate.convertAndSend(PRODUCT_EXCHANGE, STOCK_RELEASED_ROUTING_KEY, event);
            logger.info("Published STOCK_RELEASED event for product: {} with quantity: {}", 
                product.getId(), releasedQuantity);
        } catch (Exception e) {
            logger.error("Failed to publish STOCK_RELEASED event for product: {}", product.getId(), e);
        }
    }

    public static class ProductEvent {
        private String eventType;
        private String productId;
        private String name;
        private String sku;
        private java.math.BigDecimal price;
        private Integer stockQuantity;
        private String category;
        private String status;
        private java.time.LocalDateTime timestamp;

        public ProductEvent() {
            this.timestamp = java.time.LocalDateTime.now();
        }

        public ProductEvent(String eventType, Product product) {
            this();
            this.eventType = eventType;
            this.productId = product.getId();
            this.name = product.getName();
            this.sku = product.getSku();
            this.price = product.getPrice();
            this.stockQuantity = product.getStockQuantity();
            this.category = product.getCategory();
            this.status = product.getStatus().toString();
        }

        // Getters and Setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }

        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getSku() { return sku; }
        public void setSku(String sku) { this.sku = sku; }

        public java.math.BigDecimal getPrice() { return price; }
        public void setPrice(java.math.BigDecimal price) { this.price = price; }

        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }

    public static class StockEvent {
        private String eventType;
        private String productId;
        private Integer quantity;
        private java.time.LocalDateTime timestamp;

        public StockEvent() {
            this.timestamp = java.time.LocalDateTime.now();
        }

        public StockEvent(String eventType, String productId, Integer quantity) {
            this();
            this.eventType = eventType;
            this.productId = productId;
            this.quantity = quantity;
        }

        // Getters and Setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }

        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}