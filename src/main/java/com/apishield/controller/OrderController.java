package com.apishield.controller;

import com.apishield.dto.CreateOrderRequest;
import com.apishield.dto.OrderResponse;
import com.apishield.entity.ApiOrder;
import com.apishield.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create an order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication) {

        ApiOrder order = orderService.createOrder(
                authentication.getName(),
                request.getProductName()
        );

        return convertToResponse(order);
    }

    // Get all orders belonging to logged-in user
    @GetMapping
    public List<OrderResponse> getMyOrders(
            Authentication authentication) {

        List<ApiOrder> orders =
                orderService.getMyOrders(authentication.getName());

        return orders.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get one order belonging to logged-in user
    @GetMapping("/{id}")
    public OrderResponse getMyOrder(
            @PathVariable Long id,
            Authentication authentication) {

        ApiOrder order = orderService.getMyOrder(
                id,
                authentication.getName()
        );

        return convertToResponse(order);
    }

    // Convert database entity into safe API response
    private OrderResponse convertToResponse(ApiOrder order) {

        return new OrderResponse(
                order.getId(),
                order.getProductName(),
                order.getOwner().getId()
        );
    }
}