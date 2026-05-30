package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class VnpayRefundRequest {

    @DecimalMin(value = "1", message = "Refund amount must be greater than 0")
    private BigDecimal amount;

    private String reason;

    /**
     * VNPay transaction type: 02 = full refund, 03 = partial refund.
     * The current order lifecycle only supports full deposit refund.
     */
    private String transactionType = "02";
}
