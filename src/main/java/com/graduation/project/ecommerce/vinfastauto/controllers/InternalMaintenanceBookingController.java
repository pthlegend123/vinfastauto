package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MaintenanceBookingDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AssignTechnicianRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.MaintenanceCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.MaintenanceBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/internal/maintenance")
@RequiredArgsConstructor
public class InternalMaintenanceBookingController {

    private final MaintenanceBookingService maintenanceBookingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<MaintenanceBookingDto>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String bookingCode,
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) MaintenanceStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("scheduledDate").descending());
        PagedResponse<MaintenanceBookingDto> result = maintenanceBookingService.searchBookings(
                bookingCode, customerCode, status, fromDate, toDate, pageable);
        return ResponseEntity.ok(ApiResponse.success("Danh sách lịch bảo dưỡng", result));
    }

    @GetMapping("/{bookingCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> getDetail(@PathVariable String bookingCode) {
        MaintenanceBookingDto dto = maintenanceBookingService.getBookingDetail(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Chi tiết lịch bảo dưỡng", dto));
    }

    @PostMapping("/{bookingCode}/confirm")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> confirm(@PathVariable String bookingCode) {
        MaintenanceBookingDto dto = maintenanceBookingService.confirm(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Xác nhận lịch bảo dưỡng thành công", dto));
    }

    @PostMapping("/{bookingCode}/start")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> start(@PathVariable String bookingCode) {
        MaintenanceBookingDto dto = maintenanceBookingService.startProgress(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Bắt đầu thực hiện bảo dưỡng", dto));
    }

    @PostMapping("/{bookingCode}/complete")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> complete(@PathVariable String bookingCode) {
        MaintenanceBookingDto dto = maintenanceBookingService.complete(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Hoàn tất bảo dưỡng", dto));
    }

    @PostMapping("/{bookingCode}/cancel")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> cancel(
            @PathVariable String bookingCode,
            @RequestBody(required = false) MaintenanceCancelRequest request) {
        MaintenanceBookingDto dto = maintenanceBookingService.cancelByStaff(bookingCode, request);
        return ResponseEntity.ok(ApiResponse.success("Hủy lịch bảo dưỡng thành công", dto));
    }

    @PutMapping("/{bookingCode}/assign-technician")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceBookingDto>> assignTechnician(
            @PathVariable String bookingCode,
            @RequestBody AssignTechnicianRequest request) {
        MaintenanceBookingDto dto = maintenanceBookingService.assignTechnician(bookingCode, request);
        return ResponseEntity.ok(ApiResponse.success("Gán kỹ thuật viên thành công", dto));
    }
}
