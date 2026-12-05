package com.japapohns.japapohnsapi.payment;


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
@Table(name = "PAYMENT")
public class PaymentEntity {
    @Id
    @Column(name = "paymentId")
    private Integer id;

    @Column(name = "paymentMethod")
    private String paymentMethod;

    @Column(name = "amount")
    private Integer amount;

    @Column(name = "paymentDate")
    private LocalDateTime paymentDate;

    @Column(name = "fk_paymentID")
    private Integer customerId;

    @Column(name = "fk_orderID")
    private Integer orderId;

    public PaymentEntity() {
    }
}
