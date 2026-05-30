package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HandoverRescheduleRequest {

    @NotNull
    private LocalDateTime requestedHandoverDate;

    private String reason;
}
