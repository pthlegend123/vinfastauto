package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Request để cập nhật (dời ngày) lịch lái thử
 */
@Data
public class TestDriveUpdateRequest {

    /** Ngày giờ mới để lái thử */
    private LocalDateTime newScheduledDate;

    /** Ghi chú mới (tùy chọn) */
    private String note;
}
