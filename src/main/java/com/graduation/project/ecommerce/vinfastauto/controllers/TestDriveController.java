package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveUpdateRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.TestDriveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Customer endpoints cho test drive — yêu cầu xác thực
 */
@RestController
@RequestMapping("/test-drives")
@RequiredArgsConstructor
public class TestDriveController {

    private final TestDriveService testDriveService;

    /**
     * POST /test-drives/book
     * Khách hàng đặt lịch lái thử mới
     */
    @PostMapping("/book")
    public ResponseEntity<ApiResponse<TestDriveDto>> bookTestDrive(
            @RequestBody TestDriveCreateRequest request) {
        String customerCode = getAuthenticatedCustomerCode();
        TestDriveDto dto = testDriveService.bookTestDrive(customerCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đặt lịch lái thử thành công", dto));
    }

    /**
     * GET /test-drives/my-bookings
     * Lấy danh sách lịch lái thử của khách hàng hiện tại
     */
    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponse<List<TestDriveDto>>> getMyBookings() {
        String customerCode = getAuthenticatedCustomerCode();
        List<TestDriveDto> bookings = testDriveService.getCustomerBookings(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lịch lái thử thành công", bookings));
    }

    /**
     * GET /test-drives/{testDriveCode}
     * Lấy chi tiết lịch lái thử
     */
    @GetMapping("/{testDriveCode}")
    public ResponseEntity<ApiResponse<TestDriveDto>> getTestDrive(
            @PathVariable String testDriveCode) {
        TestDriveDto dto = testDriveService.getTestDriveByCode(testDriveCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết lịch lái thử thành công", dto));
    }

    /**
     * PUT /test-drives/{testDriveCode}/reschedule
     * Khách hàng dời ngày lái thử
     */
    @PutMapping("/{testDriveCode}/reschedule")
    public ResponseEntity<ApiResponse<TestDriveDto>> rescheduleTestDrive(
            @PathVariable String testDriveCode,
            @RequestBody TestDriveUpdateRequest request) {
        TestDriveDto dto = testDriveService.rescheduleTestDrive(testDriveCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lịch lái thử thành công", dto));
    }

    /**
     * POST /test-drives/{testDriveCode}/cancel
     * Khách hàng hủy lịch lái thử
     */
    @PostMapping("/{testDriveCode}/cancel")
    public ResponseEntity<ApiResponse<TestDriveDto>> cancelTestDrive(
            @PathVariable String testDriveCode,
            @RequestBody TestDriveCancelRequest request) {
        TestDriveDto dto = testDriveService.cancelTestDrive(testDriveCode, request);
        return ResponseEntity.ok(ApiResponse.success("Hủy lịch lái thử thành công", dto));
    }

    // ===== Helper methods =====

    /**
     * Lấy mã khách hàng từ JWT token (username trong context)
     */
    private String getAuthenticatedCustomerCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
