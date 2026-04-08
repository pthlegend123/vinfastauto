package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.OtpVerification;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OtpVerificationRepository;
import com.graduation.project.ecommerce.vinfastauto.services.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final PasswordEncoder passwordEncoder;
    private final CustomerMapper customerMapper;

    private final SecureRandom random = new SecureRandom();

    // ─── Bước 1 ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void sendOtp(OtpSendRequest request) {
        String phone = request.getPhone();

        if (customerRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);

        // Xóa OTP cũ của số điện thoại này trước khi tạo mới
        otpRepository.deleteAllByPhone(phone);

        String code = generateOtpCode();
        OtpVerification otp = OtpVerification.builder()
                .phone(phone)
                .otpCode(code)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .build();

        otpRepository.save(otp);

        // Thay thế bằng SMS gateway thực tế khi production
        log.info("[OTP] Gửi mã xác thực đến {}: {}", phone, code);
        System.out.println(">>> [OTP] Số điện thoại: " + phone + " — Mã OTP: " + code);
    }

    // ─── Bước 2 ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void verifyOtp(OtpVerifyRequest request) {
        OtpVerification otp = otpRepository
                .findTopByPhoneAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                        request.getPhone(), LocalDateTime.now())
                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_FOUND));

        if (!otp.getOtpCode().equals(request.getOtpCode()))
            throw new AppException(ErrorCode.OTP_INVALID);

        otp.setIsVerified(true);
        otpRepository.save(otp);
    }

    // ─── Bước 3 ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CustomerDto registerAfterVerify(PhoneRegisterRequest request) {
        String phone = request.getPhone();

        // Security checkpoint: bắt buộc phải có OTP đã xác thực cho số điện thoại này
        OtpVerification verified = otpRepository
                .findTopByPhoneAndIsVerifiedTrueOrderByCreatedAtDesc(phone)
                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_VERIFIED));

        // Kiểm tra lại phòng trường hợp race condition
        if (customerRepository.existsByPhone(phone))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);

        Customer customer = Customer.builder()
                .customerCode(generateCustomerCode())
                .fullName(request.getFullName())
                .phone(phone)
                .isPhoneVerified(true)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        CustomerDto dto = customerMapper.toDto(customerRepository.save(customer));

        // Dọn dẹp bản ghi OTP sau khi đăng ký thành công
        otpRepository.delete(verified);

        return dto;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private String generateOtpCode() {
        int code = random.nextInt(900_000) + 100_000; // 100000–999999
        return String.valueOf(code);
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }
}
