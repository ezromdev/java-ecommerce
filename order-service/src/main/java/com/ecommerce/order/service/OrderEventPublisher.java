package com.ecommerce.order.service;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventPublisher.class);
    
    private final RabbitTemplate rabbitTemplate;
    
    // Exchange and routing keys
    private static final String ORDER_EXCHANGE = "order.exchange";
    private static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    private static final String ORDER_CONFIRMED_ROUTING_KEY = "order.confirmed";
    private static final String ORDER_CANCELLED_ROUTING_KEY = "order.cancelled";
    private static final String ORDER_SHIPPED_ROUTING_KEY = "order.shipped";
    private static final String ORDER_DELIVERED_ROUTING_KEY = "order.delivered";

    @Autowired
    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(Order order) {
        try {
            OrderEvent event = new OrderEvent("ORDER_CREATED", order);
            rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_CREATED_ROUTING_KEY, event);
            logger.info("Published ORDER_CREATED event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish ORDER_CREATED event for order: {}", order.getId(), e);
        }
    }

    public void publishOrderConfirmed(Order order) {
        try {
            OrderEvent event = new OrderEvent("ORDER_CONFIRMED", order);
            rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_CONFIRMED_ROUTING_KEY, event);
            logger.info("Published ORDER_CONFIRMED event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish ORDER_CONFIRMED event for order: {}", order.getId(), e);
        }
    }

    public void publishOrderCancelled(Order order) {
        try {
            OrderEvent event = new OrderEvent("ORDER_CANCELLED", order);
            rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_CANCELLED_ROUTING_KEY, event);
            logger.info("Published ORDER_CANCELLED event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish ORDER_CANCELLED event for order: {}", order.getId(), e);
        }
    }

    public void publishOrderShipped(Order order) {
        try {
            OrderEvent event = new OrderEvent("ORDER_SHIPPED", order);
            rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_SHIPPED_ROUTING_KEY, event);
            logger.info("Published ORDER_SHIPPED event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish ORDER_SHIPPED event for order: {}", order.getId(), e);
        }
    }

    public void publishOrderDelivered(Order order) {
        try {
            OrderEvent event = new OrderEvent("ORDER_DELIVERED", order);
            rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_DELIVERED_ROUTING_KEY, event);
            logger.info("Published ORDER_DELIVERED event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish ORDER_DELIVERED event for order: {}", order.getId(), e);
        }
    }

    public static class OrderEvent {
        private String eventType;
        private String orderId;
        private String userId;
        private java.math.BigDecimal totalAmount;
        private String status;
        private List<OrderItemEvent> items;
        private String shippingAddress;
        private String paymentMethod;
        private java.time.LocalDateTime timestamp;

        public OrderEvent() {
            this.timestamp = java.time.LocalDateTime.now();
        }

        public OrderEvent(String eventType, Order order) {
            this();
            this.eventType = eventType;
            this.orderId = order.getId();
            this.userId = order.getUserId();
            this.totalAmount = order.getTotalAmount();
            this.status = order.getStatus().toString();
            this.shippingAddress = order.getShippingAddress();
            this.paymentMethod = order.getPaymentMethod();
            this.items = order.getItems().stream()
                .map(OrderItemEvent::new)
                .collect(Collectors.toList());
        }

        // Getters and Setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public java.math.BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(java.math.BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public List<OrderItemEvent> getItems() { return items; }
        public void setItems(List<OrderItemEvent> items) { this.items = items; }

        public String getShippingAddress() { return shippingAddress; }
        public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }

    public static class OrderItemEvent {
        private String productId;
        private String productName;
        private String productSku;
        private Integer quantity;
        private java.math.BigDecimal price;

        public OrderItemEvent() {}

        public OrderItemEvent(OrderItem item) {
            this.productId = item.getProductId();
            this.productName = item.getProductName();
            this.productSku = item.getProductSku();
            this.quantity = item.getQuantity();
            this.price = item.getPrice();
        }

        // Getters and Setters
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getProductSku() { return productSku; }
        public void setProductSku(String productSku) { this.productSku = productSku; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public java.math.BigDecimal getPrice() { return price; }
        public void setPrice(java.math.BigDecimal price) { this.price = price; }
    }
}