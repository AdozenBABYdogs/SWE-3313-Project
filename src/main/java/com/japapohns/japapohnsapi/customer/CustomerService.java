package com.japapohns.japapohnsapi.customer;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Handle customer creation, updates, searches and deletion.
 */
@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    /**
     * Initialize customer repository.
     *
     * @param customerRepository customer records
     */
    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    /**
     * Check if required customer information is missing.
     *
     * @param request customer information
     */
    private void checkCustomer(CustomerRequest request){
        if (request.firstName() == null || request.firstName().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        }

        if (request.lastName() == null || request.lastName().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name is required");
        }

        if (request.phoneNumber() == null || request.phoneNumber().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
        }
    }

    /**
     * Create customer if phone number does not exist.
     *
     * @param request customer information
     * @return created customer
     */
    public CustomerResponse createCustomer(CustomerRequest request){
        checkCustomer(request);

        if (customerRepository.existsByPhoneNumber(request.phoneNumber())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer already exists");
        }

        CustomerEntity customer = new CustomerEntity();

        long customerId = 1;

        for (CustomerEntity existingCustomer : customerRepository.findAll()) {
            if (existingCustomer.getId() >= customerId) {
                customerId = existingCustomer.getId() + 1;
            }
        }

        customer.setId(customerId);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        customer.setSubdivision(request.subdivision());
        customer.setNearestIntersection(request.nearestIntersection());
        customer.setCardType(request.cardType());
        customer.setDeliveryNotes(request.deliveryNotes());

        customerRepository.save(customer);

        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getSubdivision(),
                customer.getNearestIntersection(),
                customer.getCardType(),
                customer.getDeliveryNotes());
    }

    /**
     * Update existing customer information.
     *
     * @param phoneNumber customer phone number
     * @param request updated information
     * @return updated customer
     */
    public CustomerResponse updateCustomer(String phoneNumber, CustomerRequest request){
        checkCustomer(request);

        if (!phoneNumber.equals(request.phoneNumber()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number does not match request");

        CustomerEntity customer = customerRepository
                .findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        customer.setSubdivision(request.subdivision());
        customer.setNearestIntersection(request.nearestIntersection());
        customer.setCardType(request.cardType());
        customer.setDeliveryNotes(request.deliveryNotes());

        customerRepository.save(customer);

        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getSubdivision(),
                customer.getNearestIntersection(),
                customer.getCardType(),
                customer.getDeliveryNotes());
    }

    /**
     * Delete customer from database.
     *
     * @param phoneNumber customer phone number
     */
    public void deleteCustomer(String phoneNumber){
        CustomerEntity customer = customerRepository
                .findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        customerRepository.delete(customer);
    }

    /**
     * Find customer by phone number.
     *
     * @param phoneNumber customer phone number
     * @return customer information
     */
    public CustomerResponse getCustomerByPhoneNumber(String phoneNumber){
        CustomerEntity customer = customerRepository
                .findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getSubdivision(),
                customer.getNearestIntersection(),
                customer.getCardType(),
                customer.getDeliveryNotes());
    }

    /**
     * Find customers by last name.
     *
     * @param lastName customer last name
     * @return list of matching customers
     */
    public List<CustomerResponse> getCustomersByLastName(String lastName){
        List<CustomerEntity> customers = customerRepository.findByLastNameIgnoreCase(lastName);

        return customers.stream().map(customer -> new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getSubdivision(),
                customer.getNearestIntersection(),
                customer.getCardType(),
                customer.getDeliveryNotes()
        )).toList();
    }

}