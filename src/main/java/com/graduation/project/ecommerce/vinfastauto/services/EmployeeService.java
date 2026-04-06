package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;

public interface EmployeeService {

    EmployeeDto register(EmployeeRegisterRequest request);

    EmployeeLoginResponse login(LoginRequest request);
}
