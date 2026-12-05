package com.japapohns.japapohnsapi.order;

import com.japapohns.japapohnsapi.customer.CustomerEntity;
import com.japapohns.japapohnsapi.customer.CustomerRepository;
import com.japapohns.japapohnsapi.menu.MenuItemResponse;
import com.japapohns.japapohnsapi.menu.MenuService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final MenuService menuService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;

    public OrderService(MenuService menuService, OrderRepository orderRepository, CustomerRepository customerRepository, OrderItemRepository orderItemRepository){

        this.menuService = menuService;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    public BigDecimal calculateTotal(CreateOrderRequest request){
        if (request.items() == null || request.items().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain items");
        }

        if (request.phoneNumber() == null || request.phoneNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer phone number is required");
        }

        if (request.orderType() == null ||
                (!request.orderType().equalsIgnoreCase("PICKUP") &&
                        !request.orderType().equalsIgnoreCase("DELIVERY"))) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order type must be PICKUP or DELIVERY");
        }

        if (request.readyInMinutes() != null && request.readyInMinutes() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Pickup duration cannot be negative");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest item : request.items()) {

            if (item.quantity() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid quantity");
            }

            MenuItemResponse menuItem = menuService
                    .getMenuItemById(item.menuItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Menu item not found"));

            BigDecimal price = menuItem.price();

            if ("PIZZA".equalsIgnoreCase(menuItem.category())) {

                if (item.size() == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Pizza size is required");
                }

                switch (item.size().toUpperCase()) {
                    case "SMALL" -> {
                    }
                    case "MEDIUM" -> price = price.add(new BigDecimal("2.00"));
                    case "LARGE" -> price = price.add(new BigDecimal("4.00"));
                    case "XL", "EXTRA LARGE" -> price = price.add(new BigDecimal("6.00"));
                    default -> throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid pizza size");
                }

                List<String> validCrusts = List.of(
                        "THIN", "REGULAR", "PAN", "THICK", "NY"
                );

                if (item.crustType() == null ||
                        !validCrusts.contains(item.crustType().toUpperCase())) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid crust type");
                }

                List<String> validSauces = List.of(
                        "MARINARA", "ALFREDO", "BBQ"
                );

                if (item.sauceType() == null ||
                        !validSauces.contains(item.sauceType().toUpperCase())) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid sauce type");
                }

                List<String> validToppings = List.of(
                        "CHEESE", "ONION", "PINEAPPLE",
                        "JALAPEÑO", "JALAPENO", "OLIVES", "MUSHROOM",
                        "PEPPERONI", "CHICKEN", "ITALIAN SAUSAGE",
                        "SAUSAGE", "BACON", "BEEF", "PEPPER"
                );

                if (item.toppings() != null) {
                    for (String topping : item.toppings()) {

                        if (topping == null ||
                                !validToppings.contains(topping.toUpperCase())) {

                            throw new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST, "Invalid topping");
                        }

                        price = price.add(new BigDecimal("1.00"));
                    }
                }
            }

            if ("BEVERAGE".equalsIgnoreCase(menuItem.category())) {

                if (item.size() == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Beverage size is required");
                }

                switch (item.size().toUpperCase()) {
                    case "SMALL" -> {
                    }
                    case "MEDIUM" -> price = price.add(new BigDecimal("0.50"));
                    case "BIG" -> price = price.add(new BigDecimal("1.00"));
                    default -> throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid beverage size");
                }
            }

            total = total.add(
                    price.multiply(BigDecimal.valueOf(item.quantity()))
            );
        }

        return total;
    }

    @Transactional
    public OrderEntity saveOrder(CreateOrderRequest request){

        CustomerEntity customer = customerRepository.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        BigDecimal total = calculateTotal(request);

        int orderId = 1;

        for (OrderEntity order : orderRepository.findAll()) {
            if (order.getId() >= orderId) {
                orderId = order.getId() + 1;
            }
        }

        OrderEntity order = new OrderEntity();
        order.setId(orderId);
        order.setCustomerId(customer.getId().intValue());
        order.setOrderType(request.orderType().toUpperCase());
        order.setStatus("PLACED");

        int minutes = request.readyInMinutes() == null || request.readyInMinutes() == 0 ? 15 : request.readyInMinutes();
        order.setPickupTime(LocalDateTime.now().plusMinutes(minutes));
        order.setTotalAmount(total);

        StringBuilder itemNames = new StringBuilder();
        for (OrderItemRequest item : request.items()){
            MenuItemResponse menuItem = menuService.getMenuItemById(item.menuItemId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

            itemNames.append(item.quantity()).append(" x ");

            if (item.size() != null){
                itemNames.append(item.size()).append(" ");
            }

            itemNames.append(menuItem.name());

            if (item.toppings() != null && !item.toppings().isEmpty()){
                for (String topping: item.toppings()) {
                    itemNames.append("\n      ").append(topping);
                }
            }

            itemNames.append("\n");
        }

        order.setItems(itemNames.toString());
        orderRepository.save(order);

        int itemId = 1;

        for (OrderItemEntity item : orderItemRepository.findAll()){
            if (item.getId() >= itemId) {
                itemId = item.getId() + 1;
            }
        }

        for (OrderItemRequest item : request.items()) {
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setId(itemId);
            orderItem.setOrderId(orderId);
            orderItem.setQuantity(item.quantity());
            orderItem.setSize(item.size());
            orderItem.setCrustType(item.crustType());
            orderItem.setSauceType(item.sauceType());

            itemId++;

            if (item.toppings() != null) {
                orderItem.setToppings(String.join(", ", item.toppings()));
            }

            OrderItemRequest singleItem = new OrderItemRequest(
                    item.menuItemId(),
                    1,
                    item.size(),
                    item.crustType(),
                    item.sauceType(),
                    item.toppings());

            CreateOrderRequest singleItemOrder = new CreateOrderRequest(
                    request.phoneNumber(),
                    request.orderType(),
                    java.util.List.of(singleItem), 0);

            BigDecimal itemPrice = calculateTotal(singleItemOrder);
            orderItem.setItemPrice(itemPrice);
            orderItemRepository.save(orderItem);
        }

        return order;
    }

    public OrderDetailsResponse getOrder(Integer id){
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        return new OrderDetailsResponse(order, orderItemRepository.findByOrderId(id));
    }

    public List<OrderEntity> getAllOrders(){
        return orderRepository.findAll();
    }

    public OrderEntity updateOrderStatus(Integer id, String status){
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (status == null ||
                (!status.equalsIgnoreCase("PLACED") &&
                        !status.equalsIgnoreCase("PREPARING") &&
                        !status.equalsIgnoreCase("READY") &&
                        !status.equalsIgnoreCase("COMPLETED") &&
                        !status.equalsIgnoreCase("CANCELLED"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid order status");
        }

        order.setStatus(status.toUpperCase());
        return orderRepository.save(order);
    }

    public List<OrderEntity> getCustomerOrders(Integer customerId){
        if (!customerRepository.existsById(customerId.longValue())){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found");

        }

        List<OrderEntity> customerOrders = new ArrayList<>();
        for (OrderEntity order : orderRepository.findAll()){
            if (customerId.equals(order.getCustomerId())){
                customerOrders.add(order);
            }
        }

        return customerOrders;
    }
}