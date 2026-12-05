package com.japapohns.japapohnsapi.order;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Access order records in database.
 */
public interface OrderRepository extends JpaRepository<OrderEntity, Integer> {
}