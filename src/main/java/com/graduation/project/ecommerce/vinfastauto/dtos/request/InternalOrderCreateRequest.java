package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InternalOrderCreateRequest {

    private String customerCode;
    private String customerPhone;
    private String customerFullName;
    private String customerEmail;
    private String customerAddress;
    private String sku;
    private BigDecimal depositAmount;
    private BigDecimal totalPrice;
    private LocalDateTime handoverDate;
    private String handoverLocation;
    private String note;
}
