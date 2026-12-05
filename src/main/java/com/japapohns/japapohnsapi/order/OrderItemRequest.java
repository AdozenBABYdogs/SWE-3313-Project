package com.japapohns.japapohnsapi.order;

import java.util.List;

/**
 * Hold item selection and customization information.
 */
public record OrderItemRequest(
        Long menuItemId,
        int quantity,
        String size,
        String crustType,
        String sauceType,
        List<String> toppings) {

}