package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class OtpSendRequest {
    /** Số điện thoại cần gửi OTP */
    private String phone;
}
