package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InternalOrderStatusUpdateRequest {

    @NotNull
    private OrderStatus newStatus;

    private LocalDateTime handoverDate;

    private String handoverLocation;

    private String reason;
}
