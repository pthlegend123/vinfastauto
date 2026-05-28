package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VnpayInvoiceRequest {
    private String vnp_TxnRef;
    private String vnp_PayDate;
    private String vnp_TransactionNo;
    private String vnp_OrderInfo;
    private String vnp_Amount;
    private String vnp_ResponseCode;
}
