package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;

public interface OtpService {

    String sendOtp(OtpSendRequest request);

    void verifyOtp(OtpVerifyRequest request);

    CustomerDto registerAfterVerify(PhoneRegisterRequest request);

    String sendForgotPasswordOtp(String phone);

    void verifyForgotPasswordOtp(String phone, String otpCode);

    void consumeVerifiedForgotPasswordOtp(String phone);

    String sendEmployeeForgotPasswordOtp(String phone);

    void verifyEmployeeForgotPasswordOtp(String phone, String otpCode);

    void consumeVerifiedEmployeeForgotPasswordOtp(String phone);
}
