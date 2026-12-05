package com.japapohns.japapohnsapi.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Store order information in database.
 */
@Getter
@Setter
@Entity
@Table(name = "FOODORDER")
public class OrderEntity {
    @Id @Column(name = "orderID")
    private Integer id;

    @Column(name = "totalAmount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "status")
    private String status;

    @Column(name = "pickupTime")
    private LocalDateTime pickupTime;

    @Column(name = "orderType")
    private String orderType;

    @Column(name = "fk_customerID")
    private Integer customerId;

    @Lob
    @Column(name = "items")
    private String items;
}