package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO cho Customer — không bao gồm passwordHash
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    private Integer id;
    private String customerCode;
    private String username;
    private String fullName;
    private LocalDate dateOfBirth;
    private String phone;
    private Boolean isPhoneVerified;
    private String email;
    private Boolean isEmailVerified;
    private String address;

    // eKYC
    private String idCardNumber;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private String drivingLicenseNumber;
    private String drivingLicenseImageUrl;
    private String licenseClass;
    private KycStatus kycStatus;
    private String kycRejectionReason;

    private Status status;
    private LocalDateTime createdAt;
}
