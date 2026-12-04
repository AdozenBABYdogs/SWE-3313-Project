package com.japapohns.japapohnsapi.order;

import java.util.List;

public record OrderDetailsResponse(OrderEntity order, List<OrderItemEntity> items) {

}
