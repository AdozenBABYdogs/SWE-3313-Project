package com.japapohns.japapohnsapi.menu;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "MENUITEMS")
public class MenuItemEntity {
    @Id @Column(name = "itemID")
    private Long id;

    private String name;
    private String category;
    private Integer price;
    // private BigDecimal price;

    public MenuItemEntity(){}
}
