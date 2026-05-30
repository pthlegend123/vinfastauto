package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordResetRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordSendOtpRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ForgotPasswordVerifyOtpRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import com.graduation.project.ecommerce.vinfastauto.services.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/auth")
@RequiredArgsConstructor
public class InternalAuthController {

    private final EmployeeService employeeService;
    private final OtpService otpService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<EmployeeLoginResponse>> login(@RequestBody LoginRequest request) {
        EmployeeLoginResponse response = employeeService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<ApiResponse<String>> sendForgotPasswordOtp(
            @RequestBody ForgotPasswordSendOtpRequest request) {
        String sessionUrl = otpService.sendEmployeeForgotPasswordOtp(request.getPhone());
        return ResponseEntity.ok(ApiResponse.success(
                "Mã OTP đã được gửi. Vui lòng truy cập Telegram để nhận.", sessionUrl));
    }

    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyForgotPasswordOtp(
            @RequestBody ForgotPasswordVerifyOtpRequest request) {
        otpService.verifyEmployeeForgotPasswordOtp(request.getPhone(), request.getOtpCode());
        return ResponseEntity.ok(ApiResponse.success("Mã OTP xác thực thành công.", null));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestBody ForgotPasswordResetRequest request) {
        otpService.consumeVerifiedEmployeeForgotPasswordOtp(request.getPhone());
        employeeService.resetForgotPassword(request.getPhone(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Mật khẩu đã được đặt lại thành công.", null));
    }
}
