package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto {

    private Integer id;
    private String invoiceCode;
    private String orderCode;
    private OrderStatus orderStatus;
    private String creatorEmployeeCode;
    private String creatorEmployeeName;
    private InvoiceType invoiceType;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private String bankTransactionId;
    private String transferContent;
    private InvoiceStatus status;
    private LocalDateTime createdAt;
}
