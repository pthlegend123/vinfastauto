package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MaintenanceBookingDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateMaintenanceBookingRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.MaintenanceCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.MaintenanceBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maintenance")
@RequiredArgsConstructor
public class MaintenanceBookingController {

    private final MaintenanceBookingService maintenanceBookingService;

    private String getAuthenticatedCustomerCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @PostMapping("/book")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> book(
            @RequestBody CreateMaintenanceBookingRequest request) {
        String customerCode = getAuthenticatedCustomerCode();
        MaintenanceBookingDto dto = maintenanceBookingService.createBooking(customerCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đặt lịch bảo dưỡng thành công", dto));
    }

    @GetMapping("/my-bookings")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<MaintenanceBookingDto>>> getMyBookings() {
        String customerCode = getAuthenticatedCustomerCode();
        List<MaintenanceBookingDto> list = maintenanceBookingService.getMyBookings(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Danh sách lịch bảo dưỡng", list));
    }

    @GetMapping("/{bookingCode}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> getBooking(
            @PathVariable String bookingCode) {
        String customerCode = getAuthenticatedCustomerCode();
        MaintenanceBookingDto dto = maintenanceBookingService.getBookingByCode(bookingCode, customerCode);
        return ResponseEntity.ok(ApiResponse.success("Chi tiết lịch bảo dưỡng", dto));
    }

    @PostMapping("/{bookingCode}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> cancel(
            @PathVariable String bookingCode,
            @RequestBody(required = false) MaintenanceCancelRequest request) {
        String customerCode = getAuthenticatedCustomerCode();
        MaintenanceBookingDto dto = maintenanceBookingService.cancelByCustomer(bookingCode, customerCode, request);
        return ResponseEntity.ok(ApiResponse.success("Hủy lịch bảo dưỡng thành công", dto));
    }
}
