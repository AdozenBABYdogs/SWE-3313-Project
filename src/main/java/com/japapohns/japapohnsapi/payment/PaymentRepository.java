package com.japapohns.japapohnsapi.payment;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Access payment records in database.
 */
public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {
}