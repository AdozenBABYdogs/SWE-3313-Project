package com.japapohns.japapohnsapi.menu;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handle menu requests.
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuService menuService;
    private final AuthService authService;

    /**
     * Initialize menu and authentication services.
     *
     * @param menuService menu service
     * @param authService authentication service
     */
    public MenuController(MenuService menuService, AuthService authService) {
        this.menuService = menuService;
        this.authService = authService;
    }

    /**
     * Get all menu items.
     *
     * @return list of menu items
     */
    @GetMapping
    public List<MenuItemResponse> getAllMenuItems() {
        return menuService.getAllMenuItems();
    }

    /**
     * Add menu item if user is manager.
     *
     * @param request menu item information
     * @param token manager session token
     * @return added menu item
     */
    @PostMapping
    public ResponseEntity<MenuItemResponse> addMenuItem(
            @RequestBody MenuItemRequest request,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        MenuItemResponse item = menuService.addMenuItem(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    /**
     * Update menu item if user is manager.
     *
     * @param id menu item ID
     * @param request updated information
     * @param token manager session token
     * @return updated menu item
     */
    @PutMapping("/{id}")
    public MenuItemResponse updateMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItemRequest request,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        return menuService.updateMenuItem(id, request);
    }

    /**
     * Delete menu item if user is manager.
     *
     * @param id menu item ID
     * @param token manager session token
     * @return empty response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable Long id,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        menuService.deleteMenuItem(id);

        return ResponseEntity.noContent().build();
    }
}