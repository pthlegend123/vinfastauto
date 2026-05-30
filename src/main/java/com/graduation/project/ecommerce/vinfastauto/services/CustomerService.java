package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycReviewRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycUploadRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProfileRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;

import java.time.LocalDate;

public interface CustomerService {

    CustomerDto register(CustomerRegisterRequest request);
    LoginResponse login(LoginRequest request);

    // Customer self-service
    CustomerDto getProfile(String customerCode);
    CustomerDto updateProfile(String customerCode, UpdateProfileRequest request);
    CustomerDto uploadKyc(String customerCode, KycUploadRequest request);

    // Quên mật khẩu
    void resetPassword(String phone, String newPassword);

    // Internal (staff)
    PagedResponse<CustomerDto> getAllCustomers(
            int page,
            int size,
            KycStatus kycStatus,
            String search,
            LocalDate fromDate,
            LocalDate toDate);
    CustomerDto getCustomerDetail(String customerCode);
    CustomerDto reviewKyc(String customerCode, KycReviewRequest request);
}
