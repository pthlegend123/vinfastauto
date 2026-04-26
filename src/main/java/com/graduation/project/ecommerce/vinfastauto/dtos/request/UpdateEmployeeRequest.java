package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Request body cho cập nhật thông tin nhân viên (MANAGER only).
 */
@Data
public class UpdateEmployeeRequest {

    private String fullName;
    private String email;
    private String phone;
    private String newPassword;
}
