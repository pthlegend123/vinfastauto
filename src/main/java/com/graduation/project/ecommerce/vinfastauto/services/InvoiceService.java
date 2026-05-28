package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayResponse;

import java.util.List;

public interface InvoiceService {

    // Internal (staff)
    PagedResponse<InvoiceDto> getAllInvoices(int page, int size);
    List<InvoiceDto> getInvoicesByOrder(String orderCode);
    InvoiceDto getInvoiceDetail(String invoiceCode);
    InvoiceDto generateInvoice(String employeeCode, GenerateInvoiceRequest request);
    VnpayResponse generateVnpayInvoice(VnpayInvoiceRequest request);
}
