package com.graduation.project.ecommerce.vinfastauto.dtos.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class VnpayRefundResponse {

    private String vnpRequestId;
    private String vnpResponseCode;
    private String vnpMessage;
    private String vnpTxnRef;
    private String vnpTransactionNo;
    private String vnpAmount;
    private String vnpTransactionStatus;
    private Map<String, String> rawResponse;

    public boolean isSuccess() {
        return "00".equals(vnpResponseCode);
    }
}
