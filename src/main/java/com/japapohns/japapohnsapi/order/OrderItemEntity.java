package com.japapohns.japapohnsapi.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ORDERITEM")
public class OrderItemEntity {
    @Id @Column(name = "orderItemId")
    private Integer id;

    @Column(name = "crustType")
    private String crustType;

    @Column(name = "itemPrice")
    private Integer itemPrice;

    private String toppings;
    private Integer quantity;

    @Column(name = "squceType")
    private String sauceType;

    private String size;

    @Column(name = "fk_orderID")
    private Integer orderId;
}
