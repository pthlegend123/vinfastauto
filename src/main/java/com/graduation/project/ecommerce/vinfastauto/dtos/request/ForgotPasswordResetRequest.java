package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class ForgotPasswordResetRequest {
    private String phone;
    private String newPassword;
}
