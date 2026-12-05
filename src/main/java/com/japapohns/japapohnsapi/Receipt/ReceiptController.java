package com.japapohns.japapohnsapi.Receipt;

import com.japapohns.japapohnsapi.customer.CustomerEntity;
import com.japapohns.japapohnsapi.customer.CustomerRepository;
import com.japapohns.japapohnsapi.order.OrderEntity;
import com.japapohns.japapohnsapi.order.OrderRepository;
import com.japapohns.japapohnsapi.payment.PaymentEntity;
import com.japapohns.japapohnsapi.payment.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.japapohns.japapohnsapi.order.OrderItemEntity;
import com.japapohns.japapohnsapi.order.OrderItemRepository;

import java.util.Comparator;
import java.util.List;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Handle receipt generation and printing.
 */
@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final PaymentService paymentService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

    /**
     * Initialize repositories and service needed for receipts.
     *
     * @param orderRepository order records
     * @param orderItemRepository order item records
     * @param customerRepository customer records
     * @param paymentService payment service
     */
    public ReceiptController(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository,
            PaymentService paymentService){
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
        this.paymentService = paymentService;
    }

    /**
     * Generate receipt with order, customer and payment information.
     *
     * @param orderId order ID
     * @return receipt as plain text
     */
    @GetMapping(value = "/{orderId}", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getReceipt(@PathVariable Integer orderId){
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        CustomerEntity customer = customerRepository.findById(order.getCustomerId().longValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        PaymentEntity payment = paymentService.getPaymentForOrder(orderId);

        StringBuilder receipt = new StringBuilder();
        receipt.append("JAPA POHN'S PIZZA\n");
        receipt.append("------------------------------\n");
        receipt.append("Order #: ").append(order.getId()).append("\n");
        receipt.append("Customer: ")
                .append(customer.getFirstName()).append(" ")
                .append(customer.getLastName()).append("\n");
        receipt.append("Phone: ").append(customer.getPhoneNumber()).append("\n");
        receipt.append("Order Type: ").append(order.getOrderType()).append("\n");

        if (order.getOrderType().equals("DELIVERY")){
            receipt.append("Address: ").append(customer.getAddress()).append("\n");
        }

        receipt.append("------------------------------\n");

        List<OrderItemEntity> orderItems = orderItemRepository.findByOrderId(orderId);
        orderItems.sort(Comparator.comparingInt(OrderItemEntity::getId));

        BigDecimal subtotal = new BigDecimal("0.00");

        for (OrderItemEntity item : orderItems){
            subtotal = subtotal.add(item.getItemPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        BigDecimal deliveryFee = new BigDecimal("0.00");

        if (order.getOrderType().equals("DELIVERY")){
            deliveryFee = new BigDecimal("3.00");
        }

        BigDecimal tax = new BigDecimal("0.00");

        // Check for older orders without tax or delivery fee.
        if (order.getTotalAmount().compareTo(subtotal) == 0){
            deliveryFee = new BigDecimal("0.00");
        }
        else {
            tax = order.getTotalAmount()
                    .subtract(subtotal)
                    .subtract(deliveryFee);
        }

        int itemIndex = 0;

        for (String line : order.getItems().split("\\R")){
            if (line.isBlank()) continue;

            receipt.append(line).append("\n");

            if (line.matches("^\\d+ x .+") && itemIndex < orderItems.size()) {

                OrderItemEntity item = orderItems.get(itemIndex++);

                BigDecimal lineTotal = item.getItemPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                receipt.append("    @ $")
                        .append(item.getItemPrice())
                        .append("    $")
                        .append(lineTotal)
                        .append("\n");
            }
        }

        receipt.append("------------------------------\n");
        receipt.append("Subtotal: $").append(subtotal).append("\n");
        receipt.append("Delivery Fee: $").append(deliveryFee).append("\n");
        receipt.append("Tax (7%): $").append(tax).append("\n");
        receipt.append("------------------------------\n");
        receipt.append("TOTAL: $").append(order.getTotalAmount()).append("\n");
        receipt.append("Payment: ").append(payment.getPaymentMethod().split("_ORDER_")[0]);

        if (payment.getPaymentMethod().trim().endsWith("_REFUNDED")){
            receipt.append(" (REFUNDED)");
        }

        receipt.append("\n");
        receipt.append("Paid: ").append(payment.getPaymentDate().format(formatter)).append("\n");
        receipt.append("------------------------------\n");

        if (payment.getPaymentMethod().startsWith("CARD_ORDER_")) {
            receipt.append("\n");
            receipt.append("Signature: ___________________\n");
            receipt.append("\n");
        }

        receipt.append("Thank you for your order!\n");

        return receipt.toString();
    }

    /**
     * Send receipt to default printer.
     *
     * @param orderId order ID
     * @return printing confirmation
     */
    @PostMapping("/{orderId}/print")
    public String printReceipt(@PathVariable Integer orderId) {

        String receipt = getReceipt(orderId);

        PrintService printer = PrintServiceLookup.lookupDefaultPrintService();

        if (printer == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No default printer found");
        }

        try {
            ReceiptPrinter.printText(
                    printer,
                    Arrays.asList(receipt.split("\n"))
            );

            return "Receipt sent to printer";

        } catch (PrinterException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Printing failed");
        }
    }
}