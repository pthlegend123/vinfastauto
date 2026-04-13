package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private long totalCustomers;
    private long totalProducts;
    private long totalOrders;
    private long totalTestDrives;
    private long pendingTestDrives;
    private long activeEmployees;

    private List<OrderDto> recentOrders;
    private List<TestDriveDto> recentTestDrives;
}
