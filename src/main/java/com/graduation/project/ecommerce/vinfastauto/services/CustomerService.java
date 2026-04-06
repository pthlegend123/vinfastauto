package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;

public interface CustomerService {

    CustomerDto register(CustomerRegisterRequest request);

    LoginResponse login(LoginRequest request);
}
