package com.japapohns.japapohnsapi.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Access employee records in database.
 */
public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Integer> {

    /**
     * Find employee by username.
     *
     * @param username employee username
     * @return employee record if found
     */
    Optional<EmployeeEntity> findByUsername(String username);
}