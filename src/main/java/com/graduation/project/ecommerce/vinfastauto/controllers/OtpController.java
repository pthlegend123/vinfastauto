package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Luồng đăng ký 3 bước qua OTP:
 *   POST /otp/send    — Bước 1: gửi mã
 *   POST /otp/verify  — Bước 2: xác thực mã
 *   POST /otp/register — Bước 3: hoàn tất đăng ký
 */
@RestController
@RequestMapping("/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<String>> sendOtp(@RequestBody OtpSendRequest request) {
        String telegramBotSession = otpService.sendOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Truy cập đường dẫn để nhận OTP", telegramBotSession));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@RequestBody OtpVerifyRequest request) {
        otpService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Xác thực OTP thành công", null));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<CustomerDto>> register(@RequestBody PhoneRegisterRequest request) {
        CustomerDto dto = otpService.registerAfterVerify(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký tài khoản thành công", dto));
    }
}
