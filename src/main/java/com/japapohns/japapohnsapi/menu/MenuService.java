package com.japapohns.japapohnsapi.menu;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.swing.text.html.Option;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MenuService {
    private final MenuItemRepository menuItemRepository;

    public MenuService(MenuItemRepository menuItemRepository){
        this.menuItemRepository = menuItemRepository;
    }

    public List<MenuItemResponse> getAllMenuItems(){
        List<MenuItemResponse> menu = new ArrayList<>();

        for (MenuItemEntity item : menuItemRepository.findAll()){
            menu.add(toResponse(item));
        }

        return menu;
    }

    public Optional<MenuItemResponse> getMenuItemById(long id){
        Optional<MenuItemEntity> item = menuItemRepository.findById(id);

        if (item.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(toResponse(item.get()));
    }

    public MenuItemResponse addMenuItem(MenuItemRequest request){
        checkMenuItem(request);

        long nextId = 1;

        for (MenuItemEntity item : menuItemRepository.findAll()){
            if (item.getId() >= nextId){
                nextId = item.getId() + 1;
            }
        }

        MenuItemEntity item = new MenuItemEntity();
        item.setId(nextId);
        item.setName(request.name());
        item.setCategory(request.category().toUpperCase());
        item.setPrice(request.price().movePointRight(2).intValue());
        // item.setPrice(request.price());

        return toResponse(menuItemRepository.save(item));
    }

    public MenuItemResponse updateMenuItem(Long id, MenuItemRequest request){
        checkMenuItem(request);

        MenuItemEntity item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

        item.setName(request.name());
        item.setCategory(request.category().toUpperCase());
        item.setPrice(request.price().movePointRight(2).intValue());
        // item.setPrice(request.price());

        return toResponse(menuItemRepository.save(item));
    }

    public void deleteMenuItem(Long id){
        if (!menuItemRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found");
        }

        menuItemRepository.deleteById(id);
    }

    private MenuItemResponse toResponse(MenuItemEntity item){
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                BigDecimal.valueOf(item.getPrice(), // item.getPrice()
                        2));

    }

    private void checkMenuItem(MenuItemRequest request){
        if (request.name() == null || request.name().isBlank()
                || request.category() == null || request.category().isBlank()
                || request.price() == null
                || request.price().compareTo(BigDecimal.ZERO) <= 0
                || request.price().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid menu item");
        }

    }
}
