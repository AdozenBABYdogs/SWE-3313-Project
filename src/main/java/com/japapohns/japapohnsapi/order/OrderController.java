package com.japapohns.japapohnsapi.order;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Handle order requests.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    /**
     * Initialize order and authentication services.
     *
     * @param orderService order service
     * @param authService authentication service
     */
    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    /**
     * Calculate order price breakdown without saving order.
     *
     * @param request order information
     * @return subtotal, delivery fee, tax and total
     */
    @PostMapping("/calculate")
    public ResponseEntity<OrderCalculationResponse> calculateOrderTotal(
            @RequestBody CreateOrderRequest request) {

        return ResponseEntity.ok(orderService.calculateTotal(request));
    }

    /**
     * Create and save new order.
     *
     * @param request order information
     * @return created order
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody CreateOrderRequest request) {

        OrderEntity savedOrder = orderService.saveOrder(request);

        OrderResponse response = new OrderResponse(
                savedOrder.getId(),
                request.phoneNumber(),
                request.orderType(),
                request.items(),
                savedOrder.getTotalAmount(),
                savedOrder.getPickupTime()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Find order by ID.
     *
     * @param id order ID
     * @return order details
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailsResponse> getOrder(
            @PathVariable Integer id) {

        return ResponseEntity.ok(orderService.getOrder(id));
    }

    /**
     * Get orders for specific customer.
     *
     * @param customerId customer ID
     * @return list of customer orders
     */
    @GetMapping("/customer/{customerId}")
    public List<OrderEntity> getCustomerOrders(
            @PathVariable Integer customerId) {

        return orderService.getCustomerOrders(customerId);
    }

    /**
     * Get all orders or filter by status.
     *
     * @param status order status
     * @param token session token
     * @return list of orders
     */
    @GetMapping
    public List<OrderEntity> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireEmployee(token);

        List<OrderEntity> orders = orderService.getAllOrders();

        if (status == null || status.isBlank()) {
            return orders;
        }

        List<OrderEntity> filteredOrders = new ArrayList<>();

        for (OrderEntity order : orders) {
            if (order.getStatus().equalsIgnoreCase(status)) {
                filteredOrders.add(order);
            }
        }

        return filteredOrders;
    }

    /**
     * Update status of existing order.
     *
     * @param id order ID
     * @param status new order status
     * @param token session token
     * @return updated order
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderEntity> updateOrderStatus(
            @PathVariable Integer id,
            @RequestParam String status,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireEmployee(token);

        return ResponseEntity.ok(
                orderService.updateOrderStatus(id, status)
        );
    }
}