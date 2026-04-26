package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class EmployeeChangePasswordRequest {
    private String currentPassword;
    private String newPassword;
}
