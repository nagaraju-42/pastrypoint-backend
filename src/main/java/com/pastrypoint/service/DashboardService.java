package com.pastrypoint.service;

import com.pastrypoint.dto.response.DashboardStatsResponse;
import com.pastrypoint.entity.Order;
import com.pastrypoint.repository.IngredientRepository;
import com.pastrypoint.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final IngredientRepository ingredientRepository;

    public DashboardStatsResponse getStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek  = now.toLocalDate().with(DayOfWeek.MONDAY).atStartOfDay();
        LocalDateTime startOfMonth = now.toLocalDate().withDayOfMonth(1).atStartOfDay();

        BigDecimal todayRevenue  = safeSum(orderRepository.sumRevenueByDateRange(startOfToday, now));
        BigDecimal weekRevenue   = safeSum(orderRepository.sumRevenueByDateRange(startOfWeek, now));
        BigDecimal monthRevenue  = safeSum(orderRepository.sumRevenueByDateRange(startOfMonth, now));

        Long todayOrders   = orderRepository.countOrdersByDateRange(startOfToday, now);
        Long weekOrders    = orderRepository.countOrdersByDateRange(startOfWeek, now);
        Long pendingOrders = (long) orderRepository.findByStatusOrderByCreatedAtAsc(Order.OrderStatus.PENDING).size()
                           + orderRepository.findByStatusOrderByCreatedAtAsc(Order.OrderStatus.PREPARING).size();

        Long lowStock = (long) ingredientRepository.findLowStockIngredients().size();

        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
        orderRepository.countByStatus().forEach(row ->
                ordersByStatus.put(row[0].toString(), (Long) row[1]));

        // Build 7-day daily revenue chart
        List<DashboardStatsResponse.DailyRevenueResponse> dailyRevenue = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = now.toLocalDate().minusDays(i).atStartOfDay();
            LocalDateTime dayEnd   = dayStart.plusDays(1).minusSeconds(1);
            BigDecimal rev   = safeSum(orderRepository.sumRevenueByDateRange(dayStart, dayEnd));
            Long count       = orderRepository.countOrdersByDateRange(dayStart, dayEnd);
            dailyRevenue.add(DashboardStatsResponse.DailyRevenueResponse.builder()
                    .date(dayStart.format(DateTimeFormatter.ofPattern("MMM dd")))
                    .revenue(rev)
                    .orderCount(count)
                    .build());
        }

        return DashboardStatsResponse.builder()
                .todayRevenue(todayRevenue)
                .weekRevenue(weekRevenue)
                .monthRevenue(monthRevenue)
                .todayOrders(todayOrders)
                .weekOrders(weekOrders)
                .pendingOrders(pendingOrders)
                .lowStockIngredients(lowStock)
                .ordersByStatus(ordersByStatus)
                .dailyRevenue(dailyRevenue)
                .build();
    }

    private BigDecimal safeSum(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }
}
