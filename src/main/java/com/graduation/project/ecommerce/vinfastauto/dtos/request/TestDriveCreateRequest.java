package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Request để tạo lịch lái thử mới
 */
@Data
public class TestDriveCreateRequest {

    /** Mã sản phẩm để lái thử */
    private String productCode;

    /** Mã variant (tùy chọn) */
    private String variantCode;

    /** Ngày giờ dự kiến lái thử */
    private LocalDateTime scheduledDate;

    /** Địa điểm lái thử */
    private String location;

    /** Thời gian dự kiến (phút) — mặc định 60 */
    private Integer expectedDurationMinutes;

    /** Ghi chú từ khách hàng */
    private String note;
}
