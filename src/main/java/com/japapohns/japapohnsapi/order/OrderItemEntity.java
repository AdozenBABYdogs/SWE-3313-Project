package com.japapohns.japapohnsapi.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;

import java.math.BigDecimal;

/**
 * Store individual order items in database.
 */
@Getter
@Setter
@Entity
@Table(name = "ORDERITEM")
public class OrderItemEntity {
    @Id @Column(name = "orderItemID")
    private Integer id;

    @Column(name = "crustType")
    private String crustType;

    @Column(name = "itemPrice", precision = 10, scale = 2)
    private BigDecimal itemPrice;

    @Column(name = "toppings")
    private String toppings;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "sauceType")
    private String sauceType;

    @Column(name = "size")
    private String size;

    @Column(name = "fk_orderID")
    private Integer orderId;

    /**
     * Default order item constructor.
     */
    public OrderItemEntity() {

    }
}