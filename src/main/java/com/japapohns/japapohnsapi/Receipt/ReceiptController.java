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

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final PaymentService paymentService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

    public ReceiptController(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            PaymentService paymentService){
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.paymentService = paymentService;
    }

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
        receipt.append(order.getItems());
        receipt.append("------------------------------\n");
        receipt.append("TOTAL: $").append(BigDecimal.valueOf(order.getTotalAmount(), 2)).append("\n"); // order.getTotalAmount()
        receipt.append("Payment: ").append(payment.getPaymentMethod().split("_ORDER_")[0]);

        if (payment.getPaymentMethod().trim().endsWith("_REFUNDED")){
            receipt.append(" (REFUNDED)");
        }

        receipt.append("\n");
        receipt.append("Paid: ").append(payment.getPaymentDate().format(formatter)).append("\n");
        receipt.append("------------------------------\n");
        receipt.append("Thank you for your order!\n");

        return receipt.toString();
    }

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
