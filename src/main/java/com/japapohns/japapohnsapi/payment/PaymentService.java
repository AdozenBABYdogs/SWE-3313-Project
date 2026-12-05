package com.japapohns.japapohnsapi.payment;

import com.japapohns.japapohnsapi.order.OrderEntity;
import com.japapohns.japapohnsapi.order.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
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

        for (PaymentEntity payment : paymentRepository.findAll()) {
            if (orderId.equals(payment.getOrderId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already paid");
            }

            if (payment.getId() >= nextID) {
                nextID = payment.getId() + 1;
            }
        }

        if (!approved) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Payment declined");
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setId(nextID);
        payment.setOrderId(orderId);
        payment.setCustomerId(order.getCustomerId());
        payment.setPaymentMethod(paymentMethod.toUpperCase());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentDate(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public PaymentEntity getPayment(Integer id){
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    public PaymentEntity getPaymentForOrder(Integer orderId){
        for (PaymentEntity payment : paymentRepository.findAll()){
            if (orderId.equals(payment.getOrderId())){
                return payment;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
    }
}
