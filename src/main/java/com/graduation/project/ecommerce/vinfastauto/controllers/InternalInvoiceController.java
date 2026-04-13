package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/invoices")
@RequiredArgsConstructor
public class InternalInvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<PagedResponse<InvoiceDto>>> getAllInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<InvoiceDto> response = invoiceService.getAllInvoices(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách hóa đơn thành công", response));
    }

    @GetMapping("/by-order/{orderCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getInvoicesByOrder(
            @PathVariable String orderCode) {
        List<InvoiceDto> invoices = invoiceService.getInvoicesByOrder(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy hóa đơn theo đơn hàng thành công", invoices));
    }

    @GetMapping("/{invoiceCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceDetail(
            @PathVariable String invoiceCode) {
        InvoiceDto dto = invoiceService.getInvoiceDetail(invoiceCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết hóa đơn thành công", dto));
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> generateInvoice(
            @Valid @RequestBody GenerateInvoiceRequest request) {
        String employeeCode = getCode();
        InvoiceDto dto = invoiceService.generateInvoice(employeeCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hóa đơn thành công", dto));
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
