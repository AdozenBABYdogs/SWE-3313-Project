package com.japapohns.japapohnsapi.payment;

import com.japapohns.japapohnsapi.auth.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handle payment requests.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthService authService;

    /**
     * Initialize payment and authentication services.
     *
     * @param paymentService payment service
     * @param authService authentication service
     */
    public PaymentController(PaymentService paymentService,
                             AuthService authService) {

        this.paymentService = paymentService;
        this.authService = authService;
    }

    /**
     * Hold payment request information.
     */
    public record PaymentRequest(
            Integer orderId,
            String paymentMethod,
            boolean approved
    ) {
    }

    /**
     * Process payment for order.
     *
     * @param request payment information
     * @return processed payment
     */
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

    /**
     * Find payment by ID.
     *
     * @param id payment ID
     * @return payment information
     */
    @GetMapping("/{id}")
    public PaymentEntity getPayment(@PathVariable Integer id) {

        return paymentService.getPayment(id);
    }

    /**
     * Find payment by order ID.
     *
     * @param orderId order ID
     * @return payment information
     */
    @GetMapping("/order/{orderId}")
    public PaymentEntity getPaymentForOrder(
            @PathVariable Integer orderId) {

        return paymentService.getPaymentForOrder(orderId);
    }

    /**
     * Refund payment if user is manager.
     *
     * @param orderId order ID
     * @param token manager session token
     * @return refunded payment
     */
    @PostMapping("/order/{orderId}/refund")
    public PaymentEntity refundPayment(
            @PathVariable Integer orderId,
            @RequestHeader(value = "X-Session-Token", required = false) String token) {

        authService.requireManager(token);

        return paymentService.refundPayment(orderId);
    }
}