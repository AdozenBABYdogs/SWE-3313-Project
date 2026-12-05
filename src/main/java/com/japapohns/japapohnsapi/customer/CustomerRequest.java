package com.japapohns.japapohnsapi.customer;

/**
 * Hold information for creating or updating customer.
 */
public record CustomerRequest(String firstName,
                              String lastName,
                              String phoneNumber,
                              String address,
                              String subdivision,
                              String nearestIntersection,
                              String cardType,
                              String deliveryNotes) {
}