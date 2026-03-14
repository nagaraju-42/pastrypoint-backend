package com.pastrypoint.controller;

import com.pastrypoint.dto.request.CreateOrderRequest;
import com.pastrypoint.dto.response.ApiResponse;
import com.pastrypoint.dto.response.OrderResponse;
import com.pastrypoint.entity.Order;
import com.pastrypoint.service.OrderProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProcessingService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Order created", order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderById(id)));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getRecentOrders() {
        return ResponseEntity.ok(ApiResponse.success(orderService.getRecentOrders()));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByStatus(@PathVariable Order.OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByStatus(status)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id, @RequestParam Order.OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Order status updated", orderService.updateOrderStatus(id, status)));
    }

    @GetMapping("/kitchen")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getKitchenOrders() {
        List<OrderResponse> pending   = orderService.getOrdersByStatus(Order.OrderStatus.PENDING);
        List<OrderResponse> preparing = orderService.getOrdersByStatus(Order.OrderStatus.PREPARING);
        List<OrderResponse> ready     = orderService.getOrdersByStatus(Order.OrderStatus.READY);
        pending.addAll(preparing);
        pending.addAll(ready);
        return ResponseEntity.ok(ApiResponse.success(pending));
    }
}
