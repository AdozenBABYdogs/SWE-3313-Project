package com.japapohns.japapohnsapi.menu;

import java.math.BigDecimal;

/**
 * Hold menu item information returned to user.
 */
public record MenuItemResponse(Long id, String name, String category, BigDecimal price) {
}