package com.japapohns.japapohnsapi.payment;

import com.japapohns.japapohnsapi.order.OrderEntity;
import com.japapohns.japapohnsapi.order.OrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/**
 * Handle payment processing, searches and refunds.
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    /**
     * Initialize payment and order repositories.
     *
     * @param paymentRepository payment records
     * @param orderRepository order records
     */
    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Check payment information and save approved payment.
     *
     * @param orderId order ID
     * @param paymentMethod cash or card
     * @param approved payment approval status
     * @return saved payment
     */
    public PaymentEntity processPayment(
            Integer orderId,
            String paymentMethod,
            boolean approved) {

        if (orderId == null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order ID is required");
        }

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if ("CANCELLED".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order is cancelled");
        }

        if (paymentMethod == null ||
                (!paymentMethod.equalsIgnoreCase("CARD") &&
                        !paymentMethod.equalsIgnoreCase("CASH"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment method");
        }

        int nextId = 1;

        for (PaymentEntity payment : paymentRepository.findAll()) {

            String method = payment.getPaymentMethod();

            if (method != null &&
                    (method.trim().endsWith("_ORDER_" + orderId) ||
                            method.trim().endsWith("_ORDER_" + orderId + "_REFUNDED"))) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Order already paid");
            }

            if (payment.getId() >= nextId) {
                nextId = payment.getId() + 1;
            }
        }

        if (!approved) {
            throw new ResponseStatusException(
                    HttpStatus.PAYMENT_REQUIRED, "Payment declined");
        }

        PaymentEntity payment = new PaymentEntity();

        payment.setId(nextId);
        payment.setCustomerId(order.getCustomerId());
        payment.setPaymentMethod(
                paymentMethod.toUpperCase() + "_ORDER_" + orderId
        );
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentDate(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    /**
     * Find payment by ID.
     *
     * @param id payment ID
     * @return payment information
     */
    public PaymentEntity getPayment(Integer id) {

        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));
    }

    /**
     * Find payment associated with order.
     *
     * @param orderId order ID
     * @return payment information
     */
    public PaymentEntity getPaymentForOrder(Integer orderId) {

        for (PaymentEntity payment : paymentRepository.findAll()) {

            String method = payment.getPaymentMethod();

            if (method != null &&
                    (method.trim().endsWith("_ORDER_" + orderId) ||
                            method.trim().endsWith("_ORDER_" + orderId + "_REFUNDED"))) {

                return payment;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Payment not found");
    }

    /**
     * Mark payment as refunded.
     *
     * @param orderId order ID
     * @return updated payment
     */
    public PaymentEntity refundPayment(Integer orderId) {

        PaymentEntity payment = getPaymentForOrder(orderId);

        String method = payment.getPaymentMethod().trim();

        if (method.endsWith("_REFUNDED")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already refunded");
        }

        payment.setPaymentMethod(method + "_REFUNDED");

        return paymentRepository.save(payment);
    }
}