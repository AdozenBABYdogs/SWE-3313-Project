package com.japapohns.japapohnsapi.payment;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthService authService;

    public PaymentController(PaymentService paymentService,
                             AuthService authService) {

        this.paymentService = paymentService;
        this.authService = authService;
    }

    public record PaymentRequest(
            Integer orderId,
            String paymentMethod,
            boolean approved
    ) {
    }

    @PostMapping
    public ResponseEntity<PaymentEntity> createPayment(
            @RequestBody PaymentRequest request) {

        PaymentEntity payment = paymentService.processPayment(
                request.orderId(),
                request.paymentMethod(),
                request.approved()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    @GetMapping("/{id}")
    public PaymentEntity getPayment(@PathVariable Integer id) {

        return paymentService.getPayment(id);
    }

    @GetMapping("/order/{orderId}")
    public PaymentEntity getPaymentForOrder(
            @PathVariable Integer orderId) {

        return paymentService.getPaymentForOrder(orderId);
    }

    @PostMapping("/order/{orderId}/refund")
    public PaymentEntity refundPayment(
            @PathVariable Integer orderId,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        return paymentService.refundPayment(orderId);
    }
}