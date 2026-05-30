package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycReviewRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/internal/customers")
@RequiredArgsConstructor
public class InternalCustomerController {

    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<CustomerDto>>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) KycStatus kycStatus,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        PagedResponse<CustomerDto> response = customerService.getAllCustomers(
                page,
                size,
                kycStatus,
                search,
                fromDate,
                toDate
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách khách hàng thành công", response));
    }

    @GetMapping("/{customerCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<CustomerDto>> getCustomerDetail(@PathVariable String customerCode) {
        CustomerDto dto = customerService.getCustomerDetail(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết khách hàng thành công", dto));
    }

    @PutMapping("/{customerCode}/kyc/review")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CustomerDto>> reviewKyc(
            @PathVariable String customerCode,
            @Valid @RequestBody KycReviewRequest request) {
        CustomerDto dto = customerService.reviewKyc(customerCode, request);
        return ResponseEntity.ok(ApiResponse.success("Xét duyệt KYC thành công", dto));
    }
}
