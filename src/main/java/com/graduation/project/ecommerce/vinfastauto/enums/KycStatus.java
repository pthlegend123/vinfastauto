package com.graduation.project.ecommerce.vinfastauto.enums;

/**
 * Trạng thái xác minh danh tính (eKYC) của khách hàng
 */
public enum KycStatus {
    /** Chưa nộp hồ sơ */
    UNVERIFIED,
    /** Đã nộp, đang chờ duyệt */
    PENDING,
    /** Đã xác minh thành công */
    VERIFIED,
    /** Bị từ chối, cần nộp lại */
    REJECTED
}
