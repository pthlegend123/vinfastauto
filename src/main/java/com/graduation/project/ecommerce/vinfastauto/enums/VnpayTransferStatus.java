package com.graduation.project.ecommerce.vinfastauto.enums;

import lombok.Getter;

@Getter
public enum VnpayTransferStatus {
    VNPAY_TRANSFER_SUCCESS("00", "thành công"),
    VNPAY_TRANSFER_WARNING("07", "thành công nhưng nghi ngờ gian lận");

    private final String code;
    private final String message;

    public static String getMessageByCode(String code) {
        for (VnpayTransferStatus status : VnpayTransferStatus.values()) {
            if (status.getCode().equals(code)) {
                return status.getMessage();
            }
        }
        return "thất bại";
    }

    VnpayTransferStatus(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
