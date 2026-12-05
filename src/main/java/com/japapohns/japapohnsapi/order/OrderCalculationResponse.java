package com.japapohns.japapohnsapi.order;

import java.math.BigDecimal;

/**
 * Hold order price breakdown.
 */
public record OrderCalculationResponse(
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal tax,
        BigDecimal total) {
}