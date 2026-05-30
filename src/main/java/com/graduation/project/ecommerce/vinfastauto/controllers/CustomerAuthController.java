package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordResetRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordSendOtpRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordVerifyOtpRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import com.graduation.project.ecommerce.vinfastauto.services.OtpService;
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
    private final OtpService otpService;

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

    /** POST /auth/customer/forgot-password/send-otp — Bước 1: Gửi OTP */
    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<ApiResponse<String>> sendForgotPasswordOtp(
            @RequestBody ForgotPasswordSendOtpRequest request) {
        String sessionUrl = otpService.sendForgotPasswordOtp(request.getPhone());
        return ResponseEntity.ok(ApiResponse.success("Mã OTP đã được gửi. Vui lòng truy cập Telegram để nhận.", sessionUrl));
    }

    /** POST /auth/customer/forgot-password/verify-otp — Bước 2: Xác thực OTP */
    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyForgotPasswordOtp(
            @RequestBody ForgotPasswordVerifyOtpRequest request) {
        otpService.verifyForgotPasswordOtp(request.getPhone(), request.getOtpCode());
        return ResponseEntity.ok(ApiResponse.success("Mã OTP xác thực thành công.", null));
    }

    /** POST /auth/customer/forgot-password/reset — Bước 3: Đặt lại mật khẩu */
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestBody ForgotPasswordResetRequest request) {
        otpService.consumeVerifiedForgotPasswordOtp(request.getPhone());
        customerService.resetPassword(request.getPhone(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Mật khẩu đã được đặt lại thành công.", null));
    }
}
