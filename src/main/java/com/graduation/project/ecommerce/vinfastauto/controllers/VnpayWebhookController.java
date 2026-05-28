package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import com.graduation.project.ecommerce.vinfastauto.services.VnpayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RequestMapping("/vnpay")
@RestController
public class VnpayWebhookController {

    private final InvoiceService invoiceService;
    private final VnpayService vnpayService;

    @GetMapping("/webhook")
    public ResponseEntity<?> handleWebhook(HttpServletRequest request) {
        VnpayInvoiceRequest vnpayInvoiceRequest = VnpayInvoiceRequest.builder()
                .vnp_PayDate(request.getParameter("vnp_PayDate"))
                .vnp_OrderInfo(request.getParameter("vnp_OrderInfo"))
                .vnp_TransactionNo(request.getParameter("vnp_TransactionNo"))
                .vnp_Amount(request.getParameter("vnp_Amount"))
                .vnp_TxnRef(request.getParameter("vnp_TxnRef"))
                .vnp_ResponseCode(request.getParameter("vnp_ResponseCode"))
                .build();
        VnpayResponse vnpayResponse = null;
        if(!vnpayService.isValidSignature(request)) {
            vnpayResponse = VnpayResponse.INVALID_CHECKSUM;
        } else {
            vnpayResponse = invoiceService.generateVnpayInvoice(vnpayInvoiceRequest);
        }
        Map<String, String> response = new HashMap<>();
        response.put("RspCode", vnpayResponse.getRspCode());
        response.put("Message", vnpayResponse.getMessage());
        return ResponseEntity.ok(response);
    }
}
