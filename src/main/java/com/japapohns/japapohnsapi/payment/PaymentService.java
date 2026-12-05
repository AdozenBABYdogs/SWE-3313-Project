package com.japapohns.japapohnsapi.payment;

import com.japapohns.japapohnsapi.order.OrderEntity;
import com.japapohns.japapohnsapi.order.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository){
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public PaymentEntity processPayment(Integer orderId, String paymentMethod, boolean approved){
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if ("CANCELLED".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order cancelled");
        }

        if (paymentMethod == null ||
                (!paymentMethod.equalsIgnoreCase("CARD") &&
                !paymentMethod.equalsIgnoreCase("CASH"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payment method");
        }

        int nextID = 1;

        return null;
    }
}
