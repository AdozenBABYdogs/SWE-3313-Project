package com.japapohns.japapohnsapi.customer;

/**
 * Hold customer information returned to user.
 */
public record CustomerResponse(Long id,
                               String firstName,
                               String lastName,
                               String phoneNumber,
                               String address,
                               String subdivision,
                               String nearestIntersection,
                               String cardType,
                               String deliveryNotes) {

}