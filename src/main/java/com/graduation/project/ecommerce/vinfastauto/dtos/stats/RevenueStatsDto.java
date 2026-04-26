package com.graduation.project.ecommerce.vinfastauto.dtos.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueStatsDto {
    private BigDecimal totalRevenue;
    private long totalDeliveredOrders;
    private List<OrderStatusStatDto> ordersByStatus;
    private List<MonthlyRevenueStatDto> monthlyRevenue;
}
