package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.HandoverRescheduleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

    private Integer id;
    private String orderCode;
    private String customerCode;
    private String customerName;
    private String sku;
    private String productName;
    private String variantName;
    private String colorName;
    private String colorHex;
    private String assignedEmployeeCode;
    private String assignedEmployeeName;
    private BigDecimal depositAmount;
    private BigDecimal totalPrice;
    private LocalDateTime testDriveDate;
    private LocalDateTime handoverDate;
    private String handoverLocation;
    private LocalDateTime requestedHandoverDate;
    private String handoverRescheduleReason;
    private String handoverRescheduleNote;
    private HandoverRescheduleStatus handoverRescheduleStatus;
    private LocalDateTime handoverRescheduleReviewedAt;
    private String handoverRescheduleReviewedBy;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<OrderStatusHistoryDto> statusHistory;
}
