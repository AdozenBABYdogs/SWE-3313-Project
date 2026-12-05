package com.japapohns.japapohnsapi.menu;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuService menuService;
    private final AuthService authService;

    public MenuController(MenuService menuService, AuthService authService) {
        this.menuService = menuService;
        this.authService = authService;
    }

    @GetMapping
    public List<MenuItemResponse> getAllMenuItems() {
        return menuService.getAllMenuItems();
    }

    @PostMapping
    public ResponseEntity<MenuItemResponse> addMenuItem(
            @RequestBody MenuItemRequest request,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        MenuItemResponse item = menuService.addMenuItem(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @PutMapping("/{id}")
    public MenuItemResponse updateMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItemRequest request,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        return menuService.updateMenuItem(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable Long id,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        menuService.deleteMenuItem(id);

        return ResponseEntity.noContent().build();
    }
}