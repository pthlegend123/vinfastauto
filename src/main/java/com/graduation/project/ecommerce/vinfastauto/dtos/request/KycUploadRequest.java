package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class KycUploadRequest {

    private String idCardNumber;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private String drivingLicenseNumber;
    private String drivingLicenseImageUrl;
    private String licenseClass;
}
