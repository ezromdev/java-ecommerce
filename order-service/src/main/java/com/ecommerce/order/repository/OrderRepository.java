package com.ecommerce.order.repository;

import com.ecommerce.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    
    List<Order> findByUserId(String userId);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.status IN ('PENDING', 'CONFIRMED')")
    List<Order> findActiveOrders();
    
    @Query("SELECT o FROM Order o WHERE o.userId = ?1 AND o.status = ?2")
    List<Order> findByUserIdAndStatus(String userId, Order.OrderStatus status);
}