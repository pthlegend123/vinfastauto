package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.OtpVerification;
import com.graduation.project.ecommerce.vinfastauto.enums.OtpPurpose;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OtpVerificationRepository;
import com.graduation.project.ecommerce.vinfastauto.services.OtpService;
import com.graduation.project.ecommerce.vinfastauto.services.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpServiceImpl implements OtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;

    private final OtpVerificationRepository otpRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerMapper customerMapper;
    private final TelegramService telegramService;

    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public String sendOtp(OtpSendRequest request) {
        String phone = request.getPhone();

        if (customerRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);

        otpRepository.deleteAllByPhoneAndPurpose(phone, OtpPurpose.REGISTER);

        OtpVerification otp = buildOtp(phone, OtpPurpose.REGISTER);
        otpRepository.save(otp);
        return telegramService.generateSession(phone, OtpPurpose.REGISTER);
    }

    @Override
    @Transactional
    public void verifyOtp(OtpVerifyRequest request) {
        verifyOtpByPurpose(request.getPhone(), request.getOtpCode(), OtpPurpose.REGISTER);
    }

    @Override
    @Transactional
    public CustomerDto registerAfterVerify(PhoneRegisterRequest request) {
        String phone = request.getPhone();

        OtpVerification verified = otpRepository
                .findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(phone, OtpPurpose.REGISTER)
                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_VERIFIED));

        if (customerRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);

        if (customerRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);

        Customer customer = Customer.builder()
                .username(request.getUsername())
                .customerCode(generateCustomerCode())
                .fullName(request.getFullName())
                .phone(phone)
                .isPhoneVerified(true)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        telegramService.getCachedChatIdForPhone(phone).ifPresent(customer::setTelegramChatId);

        CustomerDto dto = customerMapper.toDto(customerRepository.save(customer));
        otpRepository.delete(verified);

        return dto;
    }

    @Override
    @Transactional
    public String sendForgotPasswordOtp(String phone) {
        if (!customerRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_NOT_REGISTERED);

        otpRepository.deleteAllByPhoneAndPurpose(phone, OtpPurpose.CUSTOMER_FORGOT_PASSWORD);

        OtpVerification otp = buildOtp(phone, OtpPurpose.CUSTOMER_FORGOT_PASSWORD);
        otpRepository.save(otp);
        return telegramService.generateSession(phone, OtpPurpose.CUSTOMER_FORGOT_PASSWORD);
    }

    @Override
    @Transactional
    public void verifyForgotPasswordOtp(String phone, String otpCode) {
        verifyOtpByPurpose(phone, otpCode, OtpPurpose.CUSTOMER_FORGOT_PASSWORD);
    }

    @Override
    @Transactional
    public void consumeVerifiedForgotPasswordOtp(String phone) {
        consumeVerifiedOtp(phone, OtpPurpose.CUSTOMER_FORGOT_PASSWORD);
    }

    @Override
    @Transactional
    public String sendEmployeeForgotPasswordOtp(String phone) {
        if (!employeeRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_NOT_REGISTERED);

        otpRepository.deleteAllByPhoneAndPurpose(phone, OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);

        OtpVerification otp = buildOtp(phone, OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
        otpRepository.save(otp);
        return telegramService.generateSession(phone, OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
    }

    @Override
    @Transactional
    public void verifyEmployeeForgotPasswordOtp(String phone, String otpCode) {
        verifyOtpByPurpose(phone, otpCode, OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
    }

    @Override
    @Transactional
    public void consumeVerifiedEmployeeForgotPasswordOtp(String phone) {
        consumeVerifiedOtp(phone, OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
    }

    private OtpVerification buildOtp(String phone, OtpPurpose purpose) {
        return OtpVerification.builder()
                .phone(phone)
                .otpCode(generateOtpCode())
                .purpose(purpose)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .build();
    }

    private void verifyOtpByPurpose(String phone, String otpCode, OtpPurpose purpose) {
        OtpVerification otp = otpRepository
                .findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                        phone, purpose, LocalDateTime.now())
                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_FOUND));

        if (!timingSafeEquals(otp.getOtpCode(), otpCode))
            throw new AppException(ErrorCode.OTP_INVALID);

        otp.setIsVerified(true);
        otpRepository.save(otp);
    }

    private void consumeVerifiedOtp(String phone, OtpPurpose purpose) {
        OtpVerification verified = otpRepository
                .findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(phone, purpose)
                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_VERIFIED));

        otpRepository.delete(verified);
    }

    private String generateOtpCode() {
        int code = random.nextInt(900_000) + 100_000;
        return String.valueOf(code);
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }

    private boolean timingSafeEquals(String a, String b) {
        if (a == null || b == null)
            return false;
        return MessageDigest.isEqual(a.getBytes(), b.getBytes());
    }
}
