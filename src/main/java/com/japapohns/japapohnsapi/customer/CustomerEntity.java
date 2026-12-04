package com.japapohns.japapohnsapi.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "CUSTOMER")
public class CustomerEntity {
    @Id
    @Column(name = "customerID")
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    private String address;

    @Column(name = "subDivision")
    private String subdivision;

    @Column(name = "nearIntersec")
    private String nearestIntersection;

    private String cardType;

    @Transient
    private String deliveryNotes;

    public CustomerEntity() {}

}
