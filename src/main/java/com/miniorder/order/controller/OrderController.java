
package com.miniorder.order.controller;

import java.util.List;
import com.miniorder.order.dto.ProductResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.miniorder.order.dto.OrderResponse;
import com.miniorder.order.dto.PlaceOrderRequest;
import com.miniorder.order.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new order

    @PostMapping
    public OrderResponse placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            @RequestHeader("Authorization") String authorization) {

        return orderService.placeOrder(request, authorization);
    }

    // Get all orders
    @GetMapping
    public List<OrderResponse> getAllOrders() {

        return orderService.getAllOrders();
    }

    // Get order by ID
    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {

        return orderService.getOrderById(id);
    }

    // Get orders by user ID
    @GetMapping("/user/{userId}")
    public List<OrderResponse> getOrdersByUserId(
            @PathVariable Long userId) {

        return orderService.getOrdersByUserId(userId);
    }

    // Cancel an order
    @PutMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable Long id) {

        return orderService.cancelOrder(id);
    }
    
    @GetMapping("/test-product/{productId}")
    public ProductResponse testProductCall(@PathVariable Long productId) {

        return orderService.testProductCall(productId);
    }
}
