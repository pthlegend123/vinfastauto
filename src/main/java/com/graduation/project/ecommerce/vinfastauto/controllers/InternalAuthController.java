package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kênh INTERNAL — chỉ dành cho nhân viên và quản lý.
 * Khách hàng đăng nhập tại đây sẽ bị lỗi USER_NOT_FOUND.
 */
@RestController
@RequestMapping("/internal/auth")
@RequiredArgsConstructor
public class InternalAuthController {

    private final EmployeeService employeeService;

    /** POST /internal/auth/login */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<EmployeeLoginResponse>> login(
            @RequestBody LoginRequest request) {
        EmployeeLoginResponse response = employeeService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }
}
