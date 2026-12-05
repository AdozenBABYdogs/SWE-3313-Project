package com.japapohns.japapohnsapi.order;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<BigDecimal> calculateOrderTotal(
            @RequestBody CreateOrderRequest request) {

        return ResponseEntity.ok(orderService.calculateTotal(request));
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailsResponse> getOrder(
            @PathVariable Integer id) {

        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @GetMapping("/customer/{customerId}")
    public List<OrderEntity> getCustomerOrders(
            @PathVariable Integer customerId) {

        return orderService.getCustomerOrders(customerId);
    }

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