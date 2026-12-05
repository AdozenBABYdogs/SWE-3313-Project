package com.japapohns.japapohnsapi.customer;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handle customer requests.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final AuthService authService;

    /**
     * Initialize customer and authentication services.
     *
     * @param customerService customer service
     * @param authService authentication service
     */
    public CustomerController(CustomerService customerService,
                              AuthService authService) {

        this.customerService = customerService;
        this.authService = authService;
    }

    /**
     * Create new customer.
     *
     * @param request customer information
     * @return created customer
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @RequestBody CustomerRequest request) {

        CustomerResponse customer = customerService.createCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(customer);
    }

    /**
     * Find customer by phone number.
     *
     * @param phoneNumber customer phone number
     * @return customer information
     */
    @GetMapping("/{phoneNumber}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String phoneNumber) {

        return ResponseEntity.ok(
                customerService.getCustomerByPhoneNumber(phoneNumber)
        );
    }

    /**
     * Update customer information.
     *
     * @param phoneNumber customer phone number
     * @param request updated information
     * @return updated customer
     */
    @PutMapping("/{phoneNumber}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String phoneNumber,
            @RequestBody CustomerRequest request) {

        return ResponseEntity.ok(
                customerService.updateCustomer(phoneNumber, request)
        );
    }

    /**
     * Delete customer if user is manager.
     *
     * @param phoneNumber customer phone number
     * @param token manager session token
     * @return empty response
     */
    @DeleteMapping("/{phoneNumber}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable String phoneNumber,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        customerService.deleteCustomer(phoneNumber);

        return ResponseEntity.noContent().build();
    }

    /**
     * Search customers by last name.
     *
     * @param lastName customer last name
     * @return list of matching customers
     */
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String lastName) {

        return ResponseEntity.ok(
                customerService.getCustomersByLastName(lastName)
        );
    }
}