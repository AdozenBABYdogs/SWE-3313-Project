package com.japapohns.japapohnsapi.auth;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handle employee and manager login requests.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Initialize authentication service.
     *
     * @param authService login service
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Store login information.
     */
    public record LoginRequest(
            String username,
            String password
    ) {
    }

    /**
     * Log in user with username and password.
     *
     * @param request login information
     * @return session token and role
     */
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        return authService.login(
                request.username(),
                request.password()
        );
    }
}