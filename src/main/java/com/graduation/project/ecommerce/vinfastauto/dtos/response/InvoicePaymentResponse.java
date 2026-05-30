package com.graduation.project.ecommerce.vinfastauto.dtos.response;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePaymentResponse {

    private InvoiceDto invoice;
    private String paymentUrl;
    private BigDecimal totalPrice;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
}
