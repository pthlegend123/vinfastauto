package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusHistoryDto {

    private Integer id;
    private String orderCode;
    private String status;
    private String note;
    private String changedByEmployee;
    private LocalDateTime createdAt;
}
