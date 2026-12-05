package com.japapohns.japapohnsapi.menu;

import java.math.BigDecimal;

/**
 * Hold information for adding or updating menu items.
 */
public record MenuItemRequest(String name, String category, BigDecimal price) {
}