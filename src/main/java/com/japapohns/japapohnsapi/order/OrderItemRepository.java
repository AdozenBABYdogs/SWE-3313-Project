package com.japapohns.japapohnsapi.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Access order items in database.
 */
public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Integer> {

    /**
     * Find order items by order ID.
     *
     * @param orderId order ID
     * @return list of order items
     */
    List<OrderItemEntity> findByOrderId(Integer orderId);
}