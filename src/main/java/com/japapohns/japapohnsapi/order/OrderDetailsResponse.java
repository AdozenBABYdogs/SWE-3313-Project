package com.japapohns.japapohnsapi.order;

import java.util.List;

/**
 * Hold order details and individual order items.
 */
public record OrderDetailsResponse(OrderEntity order, List<OrderItemEntity> items) {

}