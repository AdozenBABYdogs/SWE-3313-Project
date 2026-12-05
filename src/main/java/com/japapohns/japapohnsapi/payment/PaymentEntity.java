package com.japapohns.japapohnsapi.payment;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Store payment information in database.
 */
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

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "paymentDate")
    private LocalDateTime paymentDate;

    @Column(name = "fk_paymentID")
    private Integer customerId;

    /**
     * Default payment constructor.
     */
    public PaymentEntity() {
    }
}