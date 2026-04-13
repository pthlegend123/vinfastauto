package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderCreateRequest {

    private String sku;
    private BigDecimal depositAmount;
    private BigDecimal totalPrice;
    private LocalDateTime testDriveDate;
    private String note;
}
