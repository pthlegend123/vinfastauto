package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import lombok.Data;

/**
 * Request tạo tài khoản nhân viên — JSON, chỉ dành cho quản lý nội bộ
 */
@Data
public class EmployeeRegisterRequest {

    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;

    /** Vai trò: SALES hoặc MANAGER */
    private EmployeeRole role;
}
