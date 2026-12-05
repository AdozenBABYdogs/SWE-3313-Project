package com.japapohns.japapohnsapi.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private final Map<String, String> sessions = new HashMap<>();

    public Map<String, String> login(String username, String password) {

        String role;

        if ("employee".equals(username) && "pizza123".equals(password)) {
            role = "EMPLOYEE";
        }
        else if ("manager".equals(username) && "manager123".equals(password)) {
            role = "MANAGER";
        }
        else {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        String token = UUID.randomUUID().toString();

        sessions.put(token, role);

        return Map.of("token", token, "role", role);
    }

    public void requireEmployee(String token) {

        if (token == null || !sessions.containsKey(token)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in");
        }
    }

    public void requireManager(String token) {

        requireEmployee(token);

        if (!"MANAGER".equals(sessions.get(token))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Manager access required");
        }
    }
}