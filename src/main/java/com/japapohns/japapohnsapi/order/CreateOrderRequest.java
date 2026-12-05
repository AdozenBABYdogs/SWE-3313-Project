package com.japapohns.japapohnsapi.order;

import java.util.List;

/**
 * Hold information needed to create order.
 */
public record CreateOrderRequest(String phoneNumber,
                                 String orderType,
                                 List<OrderItemRequest> items,
                                 Integer readyInMinutes) {
}