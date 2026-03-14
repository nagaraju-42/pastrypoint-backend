package com.pastrypoint.dto.request;

import com.pastrypoint.entity.Order;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private String customerName;
    private String customerPhone;

    @NotNull(message = "Payment method is required")
    private Order.PaymentMethod paymentMethod;

    @NotEmpty(message = "Order must have at least one item")
    private List<OrderItemRequest> items;

    private String notes;
    private Double discountPercent;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Long productId;

        @NotNull
        private Integer quantity;

        private String specialInstructions;
    }
}
