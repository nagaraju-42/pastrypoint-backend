package com.pastrypoint.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private BigDecimal todayRevenue;
    private BigDecimal weekRevenue;
    private BigDecimal monthRevenue;
    private Long todayOrders;
    private Long weekOrders;
    private Long pendingOrders;
    private Long lowStockIngredients;
    private Map<String, Long> ordersByStatus;
    private List<TopProductResponse> topProducts;
    private List<DailyRevenueResponse> dailyRevenue;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProductResponse {
        private String productName;
        private Long quantitySold;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyRevenueResponse {
        private String date;
        private BigDecimal revenue;
        private Long orderCount;
    }
}
