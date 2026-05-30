package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPaymentSummaryDto {

    private String orderCode;
    private String customerCode;
    private String customerName;
    private String sku;
    private String productName;
    private OrderStatus orderStatus;
    private BigDecimal depositAmount;
    private BigDecimal totalPrice;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private boolean canCreateFinalPayment;
    private boolean canCreateDirectPurchase;
}
