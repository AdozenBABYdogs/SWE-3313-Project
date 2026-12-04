package com.japapohns.japapohnsapi.order;

import com.japapohns.japapohnsapi.menu.MenuService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class OrderService {
    private final MenuService menuService;

    public OrderService(MenuService menuService){
        this.menuService = menuService;
    }

    public BigDecimal calculateTotal(CreateOrderRequest request){
        if (request.items() == null || request.items().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain items");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest item : request.items()){
            if (item.quantity() <= 0){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
            }

            BigDecimal price = menuService.getMenuItemById(item.menuItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Menu item not found"))
                    .price();

            total = total.add(
                    price.multiply(BigDecimal.valueOf(item.quantity()))
            );
        }

        return total;
    }
}
