package com.japapohns.japapohnsapi.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Hold order information returned after order creation.
 */
public record OrderResponse(Integer orderId,
                            String phoneNumber,
                            String orderType,
                            List<OrderItemRequest> items,
                            BigDecimal total,
                            LocalDateTime pickUpTime) {
}