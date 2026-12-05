package com.japapohns.japapohnsapi.order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, OrderRepository orderRepository){
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request){

        OrderEntity savedOrder = orderService.saveOrder(request);

        OrderResponse response = new OrderResponse(
                savedOrder.getId(),
                request.phoneNumber(),
                request.orderType(),
                request.items(),
                BigDecimal.valueOf(savedOrder.getTotalAmount(), 2));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailsResponse> getOrder(
            @PathVariable Integer id) {

        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderEntity> updateOrderStatus(
            @PathVariable Integer id,
            @RequestParam String status) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(id, status)
        );
    }

    @GetMapping
    public List<OrderEntity> getAllOrders(@RequestParam(required = false) String status){
        List<OrderEntity> orders = orderService.getAllOrders();

        if (status == null || status.isBlank()){
            return orders;
        }

        List<OrderEntity> filteredOrders = new ArrayList<>();

        for (OrderEntity order : orders) {
            if (order.getStatus().equalsIgnoreCase(status)){
                filteredOrders.add(order);
            }
        }

        return filteredOrders;
    }

    @GetMapping("/customer/{customerId}")
    public List<OrderEntity> getCustomerOrders(@PathVariable Integer customerId){
        return orderService.getCustomerOrders(customerId);
    }
}
