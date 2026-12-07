package com.bubbletea.repository;

import com.bubbletea.model.Cup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for cups. The list of cups of an order is returned in the order
 * they were added (id ascending) to build the order response.
 */
public interface CupRepository extends JpaRepository<Cup, Long> {

    List<Cup> findByOrderIdOrderByIdAsc(Long orderId);
}
