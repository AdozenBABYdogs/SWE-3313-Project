package com.japapohns.japapohnsapi.order;

import java.util.List;

public record OrderItemRequest(
        Long menuItemId,
        int quantity,
        String size,
        String crustType,
        String sauceType,
        List<String> toppings) {

}
