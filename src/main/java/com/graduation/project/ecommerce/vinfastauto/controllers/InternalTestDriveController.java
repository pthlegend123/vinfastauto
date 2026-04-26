package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveStatusUpdateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.TestDriveService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Internal endpoints cho test drive — dành cho SALES & MANAGER
 * Yêu cầu xác thực và có quyền EMPLOYEE/MANAGER
 */
@RestController
@RequestMapping("/internal/test-drives")
@RequiredArgsConstructor
public class InternalTestDriveController {

    private final TestDriveService testDriveService;

    /**
     * GET /internal/test-drives
     * Lấy danh sách lịch lái thử với phân trang
     * Query params: page (default 0), size (default 10), status (optional)
     * Yêu cầu: SALES hoặc MANAGER
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<TestDriveDto>>> getAllTestDrives(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String testDriveCode,
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        PagedResponse<TestDriveDto> response = testDriveService.getAllTestDrives(page, size, status, testDriveCode, customerCode, fromDate, toDate);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lịch lái thử thành công", response));
    }

    /**
     * GET /internal/test-drives/{testDriveCode}
     * Lấy chi tiết lịch lái thử
     * Yêu cầu: SALES hoặc MANAGER
     */
    @GetMapping("/{testDriveCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<TestDriveDto>> getTestDrive(
            @PathVariable("testDriveCode") String testDriveCode) {
        TestDriveDto dto = testDriveService.getTestDriveByCode(testDriveCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết lịch lái thử thành công", dto));
    }

    /**
     * POST /internal/test-drives/{testDriveCode}/confirm
     * Nhân viên xác nhận lịch lái thử
     * Body: { "assignedEmployeeCode": "..." } (optional)
     * Yêu cầu: SALES hoặc MANAGER
     */
    @PostMapping("/{testDriveCode}/confirm")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<TestDriveDto>> confirmTestDrive(
            @PathVariable String testDriveCode,
            @RequestParam(value = "assignedEmployeeCode", required = false) String assignedEmployeeCode) {
        TestDriveDto dto = testDriveService.confirmTestDrive(testDriveCode, assignedEmployeeCode);
        return ResponseEntity.ok(ApiResponse.success("Xác nhận lịch lái thử thành công", dto));
    }

    /**
     * POST /internal/test-drives/{testDriveCode}/complete
     * Hoàn thành lịch lái thử
     * Yêu cầu: SALES hoặc MANAGER
     */
    @PostMapping("/{testDriveCode}/complete")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<TestDriveDto>> completeTestDrive(
            @PathVariable String testDriveCode) {
        TestDriveDto dto = testDriveService.completeTestDrive(testDriveCode);
        return ResponseEntity.ok(ApiResponse.success("Hoàn thành lịch lái thử thành công", dto));
    }

    /**
     * POST /internal/test-drives/{testDriveCode}/cancel
     * Manager hủy lịch lái thử (có thể do nguyên nhân từ hệ thống)
     * Body: { "cancellationReason": "..." }
     * Yêu cầu: MANAGER
     */
    @PostMapping("/{testDriveCode}/cancel")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TestDriveDto>> cancelTestDriveByStaff(
            @PathVariable String testDriveCode,
            @RequestBody TestDriveStatusUpdateRequest request) {
        TestDriveDto dto = testDriveService.cancelTestDriveByStaff(
                testDriveCode,
                request.getCancellationReason());
        return ResponseEntity.ok(ApiResponse.success("Hủy lịch lái thử thành công", dto));
    }

    /**
     * PUT /internal/test-drives/{testDriveCode}/assign-employee
     * Manager gán lại nhân viên phụ trách
     * Body: { "assignedEmployeeCode": "..." }
     * Yêu cầu: MANAGER
     */
    @PutMapping("/{testDriveCode}/assign-employee")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TestDriveDto>> reassignEmployee(
            @PathVariable String testDriveCode,
            @RequestBody TestDriveStatusUpdateRequest request) {
        TestDriveDto dto = testDriveService.reassignEmployee(
                testDriveCode,
                request.getAssignedEmployeeCode());
        return ResponseEntity.ok(ApiResponse.success("Gán lại nhân viên thành công", dto));
    }
}
