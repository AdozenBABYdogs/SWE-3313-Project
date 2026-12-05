package com.japapohns.japapohnsapi.menu;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService){
        this.menuService = menuService;
    }

    @GetMapping("/api/menu")
    public List<MenuItemResponse> getAllMenuItems(){
        return menuService.getAllMenuItems();
    }

    @PostMapping("/api/menu")
    public ResponseEntity<MenuItemResponse> addMenuItem(
            @RequestBody MenuItemRequest request) {

        MenuItemResponse item = menuService.addMenuItem(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @PutMapping("/api/menu/{id}")
    public MenuItemResponse updateMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItemRequest request) {

        return menuService.updateMenuItem(id, request);
    }

    @DeleteMapping("/api/menu/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {

        menuService.deleteMenuItem(id);

        return ResponseEntity.noContent().build();
    }
}
