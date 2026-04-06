package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Request đăng ký tài khoản khách hàng.
 * Chỉ yêu cầu thông tin cơ bản; CCCD & bằng lái bổ sung sau (KYC flow riêng).
 */
@Data
public class CustomerRegisterRequest {

    private String username;
    private String password;
    private String fullName;

    /** Bắt buộc — dùng để xác thực OTP */
    private String phone;

    /** Tuỳ chọn — có thể bổ sung sau */
    private String email;

    private String address;
}
