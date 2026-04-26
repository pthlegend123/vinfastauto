package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.DashboardStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.EmployeeStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.ProductStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.RevenueStatsDto;

public interface DashboardService {
    DashboardStatsDto getStats();
    RevenueStatsDto getRevenueStats();
    ProductStatsDto getProductStats();
    EmployeeStatsDto getEmployeeStats();
}
