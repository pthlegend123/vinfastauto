package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeChangePasswordRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateEmployeeRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

/**
 * Endpoint nội bộ — quản lý nhân viên (MANAGER only).
 */
@RestController
@RequestMapping("/internal/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/register")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> registerEmployee(
            @RequestBody EmployeeRegisterRequest request) {
        EmployeeDto dto = employeeService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo tài khoản nhân viên thành công", dto));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeDto>>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        PagedResponse<EmployeeDto> result = employeeService.getAllEmployees(page, size, role, status);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách nhân viên thành công", result));
    }

    @GetMapping("/{employeeCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> getEmployeeByCode(
            @PathVariable String employeeCode) {
        EmployeeDto dto = employeeService.getEmployeeByCode(employeeCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin nhân viên thành công", dto));
    }

    @PutMapping("/{employeeCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> updateEmployee(
            @PathVariable String employeeCode,
            @RequestBody UpdateEmployeeRequest request) {
        EmployeeDto dto = employeeService.updateEmployee(employeeCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật nhân viên thành công", dto));
    }

    @PutMapping("/{employeeCode}/deactivate")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deactivateEmployee(
            @PathVariable String employeeCode) {
        employeeService.deactivateEmployee(employeeCode);
        return ResponseEntity.ok(ApiResponse.success("Vô hiệu hóa nhân viên thành công", null));
    }

    @PutMapping("/{employeeCode}/activate")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> activateEmployee(
            @PathVariable String employeeCode) {
        employeeService.activateEmployee(employeeCode);
        return ResponseEntity.ok(ApiResponse.success("Kích hoạt nhân viên thành công", null));
    }

    /** PUT /internal/employees/change-password — Nhân viên đổi mật khẩu cá nhân (self-service, authenticated) */
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody EmployeeChangePasswordRequest request) {
        // Get the current user's employee code from JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserCode = auth.getName(); // Contains employeeCode from JWT

        employeeService.changePassword(currentUserCode, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công", null));
    }

    /** PUT /internal/employees/{employeeCode}/change-password — MANAGER đổi mật khẩu nhân viên khác */
    @PutMapping("/{employeeCode}/change-password")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> changePasswordAsManager(
            @PathVariable String employeeCode,
            @RequestBody EmployeeChangePasswordRequest request) {
        // MANAGER force-resets without needing the employee's current password
        employeeService.forceChangePassword(employeeCode, request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công", null));
    }
}
