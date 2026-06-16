package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.configs.VnpayConfig;
import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.HandoverRescheduleRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import com.graduation.project.ecommerce.vinfastauto.services.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<PagedResponse<OrderDto>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String customerCode = getCode();
        PagedResponse<OrderDto> response = orderService.getMyOrders(customerCode, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đơn hàng thành công", response));
    }

    @GetMapping("/{orderCode}")
    public ResponseEntity<ApiResponse<OrderDto>> getMyOrderDetail(
            @PathVariable String orderCode) {
        String customerCode = getCode();
        OrderDto dto = orderService.getMyOrderDetail(customerCode, orderCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đơn hàng thành công", dto));
    }

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(
            @RequestBody OrderCreateRequest request, HttpServletRequest req) throws UnsupportedEncodingException {
        String customerCode = getCode();
        String clientIp = VnpayConfig.getIpAddress(req);
        String paymentUrl = orderService.createOrder(customerCode, request, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Tạo mới đơn hàng thành công, vui lòng thanh toán",paymentUrl));
    }

    @PostMapping("/{orderCode}/deposit-payment")
    public ResponseEntity<ApiResponse<String>> createDepositPaymentUrl(
            @PathVariable String orderCode,
            HttpServletRequest req) throws UnsupportedEncodingException {
        String customerCode = getCode();
        String clientIp = VnpayConfig.getIpAddress(req);
        String paymentUrl = orderService.createDepositPaymentUrl(customerCode, orderCode, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Tạo link thanh toán đặt cọc thành công", paymentUrl));
    }

    @PostMapping("/{orderCode}/cancel")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(
            @PathVariable String orderCode,
            @RequestBody OrderCancelRequest request) {
        String customerCode = getCode();
        OrderDto dto = orderService.cancelMyOrder(customerCode, orderCode, request);
        return ResponseEntity.ok(ApiResponse.success("Hủy đơn hàng thành công", dto));
    }

    @PostMapping("/{orderCode}/handover-reschedule")
    public ResponseEntity<ApiResponse<OrderDto>> requestHandoverReschedule(
            @PathVariable String orderCode,
            @Valid @RequestBody HandoverRescheduleRequest request) {
        String customerCode = getCode();
        OrderDto dto = orderService.requestHandoverReschedule(customerCode, orderCode, request);
        return ResponseEntity.ok(ApiResponse.success("Gửi yêu cầu dời lịch nhận xe thành công", dto));
    }

    @GetMapping("/{orderCode}/invoices")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getOrderInvoices(
            @PathVariable String orderCode) {
        String customerCode = getCode();
        orderService.getMyOrderDetail(customerCode, orderCode);
        List<InvoiceDto> invoices = invoiceService.getInvoicesByOrder(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy hóa đơn thành công", invoices));
    }

    @GetMapping("/{orderCode}/invoices/{invoiceCode}/pdf")
    public ResponseEntity<byte[]> downloadOrderInvoicePdf(
            @PathVariable String orderCode,
            @PathVariable String invoiceCode) {
        String customerCode = getCode();
        byte[] pdf = invoiceService.exportCustomerInvoicePdf(customerCode, orderCode, invoiceCode);
        return invoicePdfResponse(invoiceCode, pdf);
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
