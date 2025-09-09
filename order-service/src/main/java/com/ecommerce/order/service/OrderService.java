package com.ecommerce.order.service;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.exception.InvalidOrderStateException;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.client.UserServiceClient;
import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.client.dto.UserDto;
import com.ecommerce.order.client.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceClient;

    @Autowired
    public OrderService(OrderRepository orderRepository, 
                       OrderEventPublisher eventPublisher,
                       UserServiceClient userServiceClient,
                       ProductServiceClient productServiceClient) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.userServiceClient = userServiceClient;
        this.productServiceClient = productServiceClient;
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        logger.info("Creating order for user: {}", request.getUserId());

        // Validate user exists
        UserDto user = userServiceClient.getUserById(request.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + request.getUserId());
        }

        // Create order
        Order order = new Order(
            request.getUserId(),
            BigDecimal.ZERO, // Will be calculated
            request.getShippingAddress(),
            request.getPaymentMethod()
        );

        // Process order items
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            // Validate product exists and has stock
            ProductDto product = productServiceClient.getProductById(itemRequest.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + itemRequest.getProductId());
            }

            if (!product.isAvailable()) {
                throw new IllegalArgumentException("Product not available: " + product.getName());
            }

            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName() + 
                    ". Available: " + product.getStockQuantity() + ", Requested: " + itemRequest.getQuantity());
            }

            // Reserve stock
            try {
                productServiceClient.reserveStock(itemRequest.getProductId(), itemRequest.getQuantity());
            } catch (Exception e) {
                logger.error("Failed to reserve stock for product: {}", itemRequest.getProductId(), e);
                throw new IllegalStateException("Failed to reserve stock for product: " + product.getName());
            }

            // Create order item
            OrderItem orderItem = new OrderItem(
                product.getId(),
                product.getName(),
                product.getSku(),
                itemRequest.getQuantity(),
                product.getPrice()
            );

            order.addItem(orderItem);
        }

        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Publish order created event
        eventPublisher.publishOrderCreated(savedOrder);
        
        logger.info("Order created successfully: {}", savedOrder.getId());
        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public OrderResponse confirmOrder(String id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        try {
            order.confirm();
            Order savedOrder = orderRepository.save(order);
            eventPublisher.publishOrderConfirmed(savedOrder);
            
            logger.info("Order confirmed: {}", id);
            return mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }

    public OrderResponse cancelOrder(String id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        if (!order.canBeCancelled()) {
            throw new InvalidOrderStateException("Order cannot be cancelled in current status: " + order.getStatus());
        }

        try {
            // Release reserved stock
            for (OrderItem item : order.getItems()) {
                try {
                    productServiceClient.releaseStock(item.getProductId(), item.getQuantity());
                } catch (Exception e) {
                    logger.error("Failed to release stock for product: {}", item.getProductId(), e);
                    // Continue with cancellation even if stock release fails
                }
            }

            order.cancel();
            Order savedOrder = orderRepository.save(order);
            eventPublisher.publishOrderCancelled(savedOrder);
            
            logger.info("Order cancelled: {}", id);
            return mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }

    public OrderResponse shipOrder(String id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        try {
            order.ship();
            Order savedOrder = orderRepository.save(order);
            eventPublisher.publishOrderShipped(savedOrder);
            
            logger.info("Order shipped: {}", id);
            return mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }

    public OrderResponse deliverOrder(String id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        try {
            order.deliver();
            Order savedOrder = orderRepository.save(order);
            eventPublisher.publishOrderDelivered(savedOrder);
            
            logger.info("Order delivered: {}", id);
            return mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems()
            .stream()
            .map(item -> new OrderResponse.OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getProductSku(),
                item.getQuantity(),
                item.getPrice(),
                item.getSubtotal()
            ))
            .collect(Collectors.toList());

        return new OrderResponse(
            order.getId(),
            order.getUserId(),
            order.getTotalAmount(),
            order.getStatus().toString(),
            itemResponses,
            order.getShippingAddress(),
            order.getPaymentMethod(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
}