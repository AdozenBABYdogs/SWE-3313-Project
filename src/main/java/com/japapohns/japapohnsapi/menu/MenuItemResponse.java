package com.japapohns.japapohnsapi.menu;

import java.math.BigDecimal;

public record MenuItemResponse(Long id, String name, String category, BigDecimal price) {
}
