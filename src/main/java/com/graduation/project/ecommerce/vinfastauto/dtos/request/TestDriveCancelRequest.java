package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Request để hủy lịch lái thử
 */
@Data
public class TestDriveCancelRequest {

    /** Lý do hủy */
    private String cancellationReason;
}
