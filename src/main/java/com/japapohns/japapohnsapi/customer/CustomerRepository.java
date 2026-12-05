package com.japapohns.japapohnsapi.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Access customer records in database.
 */
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    /**
     * Find customer by phone number.
     *
     * @param phoneNumber customer phone number
     * @return customer record if found
     */
    Optional<CustomerEntity> findByPhoneNumber(String phoneNumber);

    /**
     * Check if phone number exists.
     *
     * @param phoneNumber customer phone number
     * @return true if phone number exists
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Find customers by last name, ignoring capitalization.
     *
     * @param lastName customer last name
     * @return list of matching customers
     */
    List<CustomerEntity> findByLastNameIgnoreCase(String lastName);
}