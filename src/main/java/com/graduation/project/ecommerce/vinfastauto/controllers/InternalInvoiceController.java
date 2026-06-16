package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.configs.VnpayConfig;
import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderPaymentSummaryDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayRefundRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.InvoicePaymentResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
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
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) InvoiceType invoiceType,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String bankTransactionId) {
        PagedResponse<InvoiceDto> response = invoiceService.getAllInvoices(
                page,
                size,
                search,
                status,
                invoiceType,
                paymentMethod,
                fromDate,
                toDate,
                bankTransactionId
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách hóa đơn thành công", response));
    }

    @GetMapping("/by-order/{orderCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getInvoicesByOrder(@PathVariable String orderCode) {
        List<InvoiceDto> invoices = invoiceService.getInvoicesByOrder(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy hóa đơn theo đơn hàng thành công", invoices));
    }

    @GetMapping("/{invoiceCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceDetail(@PathVariable String invoiceCode) {
        InvoiceDto dto = invoiceService.getInvoiceDetail(invoiceCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết hóa đơn thành công", dto));
    }

    @GetMapping("/{invoiceCode}/pdf")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable String invoiceCode) {
        byte[] pdf = invoiceService.exportInvoicePdf(invoiceCode);
        return invoicePdfResponse(invoiceCode, pdf);
    }

    @GetMapping("/payment-summary/{orderCode}")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<OrderPaymentSummaryDto>> getOrderPaymentSummary(@PathVariable String orderCode) {
        OrderPaymentSummaryDto dto = invoiceService.getOrderPaymentSummary(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin thanh toán đơn hàng thành công", dto));
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> generateInvoice(@Valid @RequestBody GenerateInvoiceRequest request) {
        String employeeCode = getCode();
        InvoiceDto dto = invoiceService.generateInvoice(employeeCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hóa đơn thành công", dto));
    }

    @PostMapping("/generate-payment")
    @PreAuthorize("hasAnyRole('SALES', 'MANAGER')")
    public ResponseEntity<ApiResponse<InvoicePaymentResponse>> generateInvoicePayment(
            @Valid @RequestBody GenerateInvoiceRequest request,
            HttpServletRequest servletRequest) {
        String employeeCode = getCode();
        String clientIp = VnpayConfig.getIpAddress(servletRequest);
        InvoicePaymentResponse dto = invoiceService.generateInvoicePayment(employeeCode, request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hóa đơn thanh toán thành công", dto));
    }

    @PostMapping("/{invoiceCode}/refund-vnpay")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> refundVnpayDeposit(
            @PathVariable String invoiceCode,
            @Valid @RequestBody VnpayRefundRequest request,
            HttpServletRequest servletRequest) {
        String employeeCode = getCode();
        String clientIp = VnpayConfig.getIpAddress(servletRequest);
        InvoiceDto dto = invoiceService.refundVnpayDeposit(invoiceCode, employeeCode, clientIp, request);
        return ResponseEntity.ok(ApiResponse.success("Hoàn tiền VNPay thành công", dto));
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private ResponseEntity<byte[]> invoicePdfResponse(String invoiceCode, byte[] pdf) {
        String fileName = "hoa-don-" + invoiceCode + ".pdf";
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }
}
