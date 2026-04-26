package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<OrderDto>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String employeeCode = auth.getName();
        boolean isManager = isManager(auth);
        PagedResponse<OrderDto> response = orderService.getAllOrders(page, size, status, orderCode, customerCode, fromDate, toDate, employeeCode, isManager);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đơn hàng thành công", response));
    }

    @GetMapping("/{orderCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<OrderDto>> getOrderDetail(
            @PathVariable String orderCode) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String employeeCode = auth.getName();
        boolean isManager = isManager(auth);
        OrderDto dto = orderService.getOrderDetail(orderCode, employeeCode, isManager);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đơn hàng thành công", dto));
    }

    @PutMapping("/{orderCode}/status")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<OrderDto>> updateOrderStatus(
            @PathVariable String orderCode,
            @RequestParam OrderStatus newStatus) {
        String employeeCode = getCode();
        OrderDto dto = orderService.updateOrderStatus(orderCode, newStatus, employeeCode);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái đơn hàng thành công", dto));
    }

    @PutMapping("/{orderCode}/assign-employee")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<OrderDto>> assignEmployee(
            @PathVariable String orderCode,
            @RequestParam String employeeCode) {
        OrderDto dto = orderService.assignEmployee(orderCode, employeeCode);
        return ResponseEntity.ok(ApiResponse.success("Gán nhân viên thành công", dto));
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private boolean isManager(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }
}
