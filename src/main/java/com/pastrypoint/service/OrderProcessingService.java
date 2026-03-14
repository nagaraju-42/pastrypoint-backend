package com.pastrypoint.service;

import com.pastrypoint.dto.request.CreateOrderRequest;
import com.pastrypoint.dto.response.OrderResponse;
import com.pastrypoint.entity.*;
import com.pastrypoint.exception.BusinessException;
import com.pastrypoint.exception.ResourceNotFoundException;
import com.pastrypoint.repository.*;
import com.pastrypoint.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProcessingService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.05"); // 5% GST

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        UserDetailsImpl currentUser = getCurrentUser();
        User cashier = userRepository.findByUsername(currentUser.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Cashier user not found"));

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .cashier(cashier)
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .paymentMethod(request.getPaymentMethod())
                .notes(request.getNotes())
                .build();

        List<OrderItem> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemReq.getProductId()));

            if (!product.isAvailable()) {
                throw new BusinessException("Product '" + product.getName() + "' is currently unavailable");
            }
            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new BusinessException("Insufficient stock for: " + product.getName()
                        + " (available: " + product.getStockQuantity() + ")");
            }

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .lineTotal(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
                    .specialInstructions(itemReq.getSpecialInstructions())
                    .build();

            items.add(item);
            subtotal = subtotal.add(item.getLineTotal());

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (request.getDiscountPercent() != null && request.getDiscountPercent() > 0) {
            discountAmount = subtotal.multiply(BigDecimal.valueOf(request.getDiscountPercent() / 100.0))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        order.setItems(items);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setTaxAmount(taxAmount);
        order.setTotalAmount(totalAmount);
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setStatus(Order.OrderStatus.PENDING);

        return toResponse(orderRepository.save(order));
    }

    public List<OrderResponse> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtAsc(status).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getRecentOrders() {
        return orderRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id) {
        return toResponse(orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id)));
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        validateStatusTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    private void validateStatusTransition(Order.OrderStatus current, Order.OrderStatus next) {
        Map<Order.OrderStatus, List<Order.OrderStatus>> allowedTransitions = Map.of(
                Order.OrderStatus.PENDING,   List.of(Order.OrderStatus.PREPARING, Order.OrderStatus.CANCELLED),
                Order.OrderStatus.PREPARING, List.of(Order.OrderStatus.READY, Order.OrderStatus.CANCELLED),
                Order.OrderStatus.READY,     List.of(Order.OrderStatus.COMPLETED),
                Order.OrderStatus.COMPLETED, List.of(),
                Order.OrderStatus.CANCELLED, List.of()
        );
        if (!allowedTransitions.getOrDefault(current, List.of()).contains(next)) {
            throw new BusinessException("Cannot transition from " + current + " to " + next);
        }
    }

    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = String.format("%04d", new Random().nextInt(9999));
        return "PP-" + datePart + "-" + randomPart;
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private OrderResponse toResponse(Order o) {
        List<OrderResponse.OrderItemResponse> itemResponses = o.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .lineTotal(item.getLineTotal())
                        .specialInstructions(item.getSpecialInstructions())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(o.getId())
                .orderNumber(o.getOrderNumber())
                .cashierName(o.getCashier() != null ? o.getCashier().getFullName() : null)
                .customerName(o.getCustomerName())
                .customerPhone(o.getCustomerPhone())
                .status(o.getStatus())
                .paymentMethod(o.getPaymentMethod())
                .paymentStatus(o.getPaymentStatus())
                .subtotal(o.getSubtotal())
                .discountAmount(o.getDiscountAmount())
                .taxAmount(o.getTaxAmount())
                .totalAmount(o.getTotalAmount())
                .notes(o.getNotes())
                .items(itemResponses)
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }
}
