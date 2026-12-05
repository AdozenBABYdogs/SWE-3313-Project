package com.japapohns.japapohnsapi.menu;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Store menu item information in database.
 */
@Getter
@Setter
@Entity
@Table(name = "MENUITEMS")
public class MenuItemEntity {
    @Id @Column(name = "itemID")
    private Long id;

    private String name;
    private String category;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Default menu item constructor.
     */
    public MenuItemEntity(){}
}