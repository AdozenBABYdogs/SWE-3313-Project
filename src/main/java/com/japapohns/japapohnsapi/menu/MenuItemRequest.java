package com.japapohns.japapohnsapi.menu;

import java.math.BigDecimal;

public record MenuItemRequest(String name, String category, BigDecimal price) {
}
