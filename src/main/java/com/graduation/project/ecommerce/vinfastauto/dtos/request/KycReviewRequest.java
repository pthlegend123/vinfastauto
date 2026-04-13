package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class KycReviewRequest {

    /** true = approve, false = reject */
    private boolean approved;

    /** Required when approved = false */
    private String rejectionReason;
}
