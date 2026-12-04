package com.japapohns.japapohnsapi.order;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(Integer orderID,
                            String phoneNumber,
                            String orderType,
                            List<OrderItemRequest> item,
                            BigDecimal total) {
}
