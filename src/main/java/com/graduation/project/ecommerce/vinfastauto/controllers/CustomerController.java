package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycUploadRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProfileRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerDto>> getProfile() {
        String customerCode = getCode();
        CustomerDto dto = customerService.getProfile(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin hồ sơ thành công", dto));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerDto>> updateProfile(
            @RequestBody UpdateProfileRequest request) {
        String customerCode = getCode();
        CustomerDto dto = customerService.updateProfile(customerCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hồ sơ thành công", dto));
    }

    @PostMapping("/kyc")
    public ResponseEntity<ApiResponse<CustomerDto>> uploadKyc(
            @RequestBody KycUploadRequest request) {
        String customerCode = getCode();
        CustomerDto dto = customerService.uploadKyc(customerCode, request);
        return ResponseEntity.ok(ApiResponse.success("Nộp hồ sơ KYC thành công", dto));
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
