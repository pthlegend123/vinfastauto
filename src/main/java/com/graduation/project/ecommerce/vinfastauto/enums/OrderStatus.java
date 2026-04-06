package com.graduation.project.ecommerce.vinfastauto.enums;

/**
 * Trạng thái vòng đời của đơn hàng / đặt cọc
 */
public enum OrderStatus {
    /** Đơn mới tạo, chờ khách thanh toán cọc */
    PENDING_DEPOSIT,
    /** Khách đã đặt cọc thành công */
    DEPOSIT_PAID,
    /** Sale đã xác nhận đơn hàng */
    SALES_CONFIRMED,
    /** Xe đã được bàn giao cho khách */
    DELIVERED,
    /** Đơn hàng bị hủy */
    CANCELLED,
    /** Đang chờ hoàn cọc */
    REFUND_PENDING,
    /** Đã hoàn cọc xong */
    REFUNDED
}
