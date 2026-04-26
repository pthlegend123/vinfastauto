package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.DashboardStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.EmployeeStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.ProductStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.RevenueStatsDto;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
public class InternalDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats", dashboardService.getStats()));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<RevenueStatsDto>> getRevenueStats() {
        return ResponseEntity.ok(ApiResponse.success("Revenue stats", dashboardService.getRevenueStats()));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<ProductStatsDto>> getProductStats() {
        return ResponseEntity.ok(ApiResponse.success("Product stats", dashboardService.getProductStats()));
    }

    @GetMapping("/employees")
    public ResponseEntity<ApiResponse<EmployeeStatsDto>> getEmployeeStats() {
        return ResponseEntity.ok(ApiResponse.success("Employee stats", dashboardService.getEmployeeStats()));
    }
}
