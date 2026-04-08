package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;

public interface OtpService {

    /** Bước 1 — Sinh OTP và gửi đến số điện thoại */
    void sendOtp(OtpSendRequest request);

    /** Bước 2 — Xác thực mã OTP người dùng nhập */
    void verifyOtp(OtpVerifyRequest request);

    /** Bước 3 — Hoàn tất đăng ký sau khi OTP đã được xác thực */
    CustomerDto registerAfterVerify(PhoneRegisterRequest request);
}
