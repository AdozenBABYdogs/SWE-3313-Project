package com.japapohns.japapohnsapi.menu;

import org.springframework.stereotype.Service;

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

    private MenuItemResponse toResponse(MenuItemEntity item){
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                BigDecimal.valueOf(item.getPrice(), 2));
    }

}
