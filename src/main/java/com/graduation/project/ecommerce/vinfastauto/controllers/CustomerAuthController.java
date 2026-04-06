package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kênh PUBLIC — chỉ dành cho khách hàng.
 * Nhân viên đăng nhập qua /internal/auth/login sẽ bị lỗi USER_NOT_FOUND tại đây.
 */
@RestController
@RequestMapping("/auth/customer")
@RequiredArgsConstructor
public class CustomerAuthController {

    private final CustomerService customerService;

    /** POST /auth/customer/register */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<CustomerDto>> register(
            @RequestBody CustomerRegisterRequest request) {
        CustomerDto dto = customerService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký tài khoản thành công.", dto));
    }

    /** POST /auth/customer/login */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @RequestBody LoginRequest request) {
        LoginResponse response = customerService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }
}
