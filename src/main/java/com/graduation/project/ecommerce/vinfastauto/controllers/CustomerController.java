package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycUploadRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProfileRequest;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.CloudinaryService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final CustomerService customerService;
    private final CloudinaryService cloudinaryService;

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

    @PostMapping("/kyc/images")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadKycImage(
            @RequestParam MultipartFile file) {
        String contentType = file.getContentType();
        if (file.isEmpty() || contentType == null || !contentType.startsWith("image/")) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        try {
            String imageUrl = cloudinaryService.uploadImage(file);
            return ResponseEntity.ok(ApiResponse.success("Upload ảnh KYC thành công", Map.of("imageUrl", imageUrl)));
        } catch (IOException e) {
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED);
        }
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
