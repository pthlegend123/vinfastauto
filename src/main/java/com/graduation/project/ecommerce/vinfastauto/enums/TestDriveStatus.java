package com.graduation.project.ecommerce.vinfastauto.enums;

/**
 * Trạng thái lịch lái thử
 */
public enum TestDriveStatus {
    /** Khách vừa đặt lịch, chưa xác nhận */
    PENDING,
    /** Sale đã xác nhận lịch */
    CONFIRMED,
    /** Đã hoàn thành buổi lái thử */
    COMPLETED,
    /** Đã hủy (có thể do khách hoặc sale) */
    CANCELLED
}
