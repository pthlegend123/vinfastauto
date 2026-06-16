package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderPaymentSummaryDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayRefundRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.InvoicePaymentResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayResponse;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceService {

    // Internal (staff)
    PagedResponse<InvoiceDto> getAllInvoices(
            int page,
            int size,
            String search,
            InvoiceStatus status,
            InvoiceType invoiceType,
            PaymentMethod paymentMethod,
            LocalDate fromDate,
            LocalDate toDate,
            String bankTransactionId);
    List<InvoiceDto> getInvoicesByOrder(String orderCode);
    InvoiceDto getInvoiceDetail(String invoiceCode);
    OrderPaymentSummaryDto getOrderPaymentSummary(String orderCode);
    InvoiceDto generateInvoice(String employeeCode, GenerateInvoiceRequest request);
    InvoicePaymentResponse generateInvoicePayment(String employeeCode, GenerateInvoiceRequest request, String clientIp);
    InvoiceDto refundVnpayDeposit(String invoiceCode, String employeeCode, String clientIp, VnpayRefundRequest request);
    byte[] exportInvoicePdf(String invoiceCode);
    byte[] exportCustomerInvoicePdf(String customerCode, String orderCode, String invoiceCode);
    VnpayResponse generateVnpayInvoice(VnpayInvoiceRequest request);
}
