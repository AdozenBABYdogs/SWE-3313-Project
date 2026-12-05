package com.japapohns.japapohnsapi.auth;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequest(
            String username,
            String password
    ) {
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        return authService.login(
                request.username(),
                request.password()
        );
    }
}