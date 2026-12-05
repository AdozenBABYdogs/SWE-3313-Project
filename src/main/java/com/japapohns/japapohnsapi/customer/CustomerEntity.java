package com.japapohns.japapohnsapi.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Store customer information in database.
 */
@Setter
@Getter
@Entity
@Table(name = "CUSTOMER")
public class CustomerEntity {
    @Id
    @Column(name = "customerID")
    private Long id;

    @Column(name = "firstName", nullable = false)
    private String firstName;

    @Column(name = "lastName", nullable = false)
    private String lastName;

    @Column(name = "phoneNumber", nullable = false, unique = true)
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "subDivision")
    private String subdivision;

    @Column(name = "nearIntersec")
    private String nearestIntersection;

    @Column(name = "cardType")
    private String cardType;

    @Transient
    private String deliveryNotes;

    /**
     * Default customer constructor.
     */
    public CustomerEntity() {}

}