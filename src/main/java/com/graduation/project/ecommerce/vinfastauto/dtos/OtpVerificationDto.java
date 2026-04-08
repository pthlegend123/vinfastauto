package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OtpVerificationDto {
    private Integer id;
    private String phone;
    private LocalDateTime expiresAt;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    // otpCode không expose ra ngoài
}
