package com.graduation.project.ecommerce.vinfastauto.enums;

import lombok.Getter;

@Getter

public enum VnpayResponse {
    SUCCESS("00", "Confirm Success"),
    ORDER_NOT_FOUND("01", "Order not found"),
    ORDER_ALREADY_CONFIRMED("02", "Order already confirmed"),
    INVALID_AMOUNT("04", "Invalid amount"),
    ORDER_INVALID_STATUS("05", "Order invalid status"),
    INVALID_CHECKSUM("97", "Invalid Checksum"),
    UNKNOWN_ERROR("99", "Unknown Error");

    private final String RspCode;
    private final String Message;

    VnpayResponse(String RspCode, String Message){
        this.RspCode = RspCode;
        this.Message = Message;
    }
}
