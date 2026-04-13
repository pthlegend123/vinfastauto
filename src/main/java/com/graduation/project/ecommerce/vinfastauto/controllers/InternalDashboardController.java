package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.DashboardStatsDto;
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
        DashboardStatsDto stats = dashboardService.getStats();
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats", stats));
    }
}
