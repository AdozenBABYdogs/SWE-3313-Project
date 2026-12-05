package com.japapohns.japapohnsapi.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "FOODORDER")
public class OrderEntity {
    @Id @Column(name = "orderID")
    private Integer id;

    @Column(name = "totalAmount")
    private Integer totalAmount;

    @Column(name = "status")
    private String status;

    @Column(name = "pickupTime")
    private LocalDateTime pickupTime;

    @Column(name = "orderType")
    private String orderType;

    @Column(name = "fk_customerID")
    private Integer customerId;
}
