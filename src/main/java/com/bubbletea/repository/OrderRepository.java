package com.bubbletea.repository;

import com.bubbletea.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence for orders. The method existsByCustomerId is used by the customer
 * module (member A) to refuse deleting a customer who already has orders.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByCustomerId(Long customerId);
}
