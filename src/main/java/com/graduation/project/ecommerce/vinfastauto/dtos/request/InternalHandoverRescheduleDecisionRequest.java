package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InternalHandoverRescheduleDecisionRequest {

    @NotNull
    private Boolean approved;

    private String note;
}
