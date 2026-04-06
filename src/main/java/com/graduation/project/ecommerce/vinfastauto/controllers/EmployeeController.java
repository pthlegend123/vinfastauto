package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint nội bộ — chỉ dành cho MANAGER quản lý nhân viên.
 */
@RestController
@RequestMapping("/internal/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * POST /internal/employees/register
     * Chỉ MANAGER mới được tạo tài khoản nhân viên.
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> registerEmployee(
            @RequestBody EmployeeRegisterRequest request) {
        EmployeeDto dto = employeeService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo tài khoản nhân viên thành công", dto));
    }
}
