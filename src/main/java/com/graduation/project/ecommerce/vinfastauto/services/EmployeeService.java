package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateEmployeeRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;

public interface EmployeeService {

    EmployeeDto register(EmployeeRegisterRequest request);

    EmployeeLoginResponse login(LoginRequest request);

    PagedResponse<EmployeeDto> getAllEmployees(int page, int size, String role, String status);

    EmployeeDto getEmployeeByCode(String employeeCode);

    EmployeeDto updateEmployee(String employeeCode, UpdateEmployeeRequest request);

    void deactivateEmployee(String employeeCode);

    void activateEmployee(String employeeCode);

    // Đổi mật khẩu (nhân viên tự dùng)
    void changePassword(String employeeCode, String currentPassword, String newPassword);

    // MANAGER force-reset password (không cần mật khẩu cũ)
    void forceChangePassword(String employeeCode, String newPassword);
}
