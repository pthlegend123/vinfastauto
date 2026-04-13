package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GenerateInvoiceRequest {

    private String orderCode;
    private InvoiceType invoiceType;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private String bankTransactionId;
    private String transferContent;
}
