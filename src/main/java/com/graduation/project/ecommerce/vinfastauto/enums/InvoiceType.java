package com.graduation.project.ecommerce.vinfastauto.enums;

/**
 * Loại phiếu thu/chi trong quy trình bán hàng
 */
public enum InvoiceType {
    /** Phiếu thu tiền cọc */
    DEPOSIT,
    /** Phiếu thu thanh toán phần còn lại */
    FINAL_PAYMENT,
    /** Phiếu thu mua thẳng (không đặt cọc trước) */
    DIRECT_PURCHASE,
    /** Phiếu hoàn cọc */
    REFUND
}
