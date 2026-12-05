package com.japapohns.japapohnsapi.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handle login and user permissions.
 */
@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    /**
     * Initialize employee repository.
     *
     * @param employeeRepository employee records
     */
    public AuthService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Check login information and create session.
     *
     * @param username employee username
     * @param password employee password
     * @return session token and role
     */
    public Map<String, String> login(String username, String password) {

        EmployeeEntity employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        if (!employee.getPassword().equals(password)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        String role;

        if (employee.isManager()) {
            role = "MANAGER";
        }
        else {
            role = "EMPLOYEE";
        }

        String token = UUID.randomUUID().toString();

        sessions.put(token, role);

        return Map.of("token", token, "role", role);
    }

    /**
     * Check if user is logged in.
     *
     * @param token session token
     */
    public void requireEmployee(String token) {

        if (token == null || !sessions.containsKey(token)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in");
        }
    }

    /**
     * Check if user has manager access.
     *
     * @param token session token
     */
    public void requireManager(String token) {

        requireEmployee(token);

        if (!"MANAGER".equals(sessions.get(token))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Manager access required");
        }
    }
}