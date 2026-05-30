package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycReviewRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycUploadRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProfileRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerMapper customerMapper;
    private final JwtService jwtService;

    @Override
    @Transactional
    public CustomerDto register(CustomerRegisterRequest request) {
        if (customerRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        if (customerRepository.existsByPhone(request.getPhone()))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);
        if (StringUtils.hasText(request.getEmail()) && customerRepository.existsByEmail(request.getEmail()))
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);

        Customer customer = Customer.builder()
                .customerCode(generateCustomerCode())
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(StringUtils.hasText(request.getEmail()) ? request.getEmail() : null)
                .address(request.getAddress())
                .build();

        return customerMapper.toDto(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash()))
            throw new AppException(ErrorCode.WRONG_PASSWORD);

        if (customer.getStatus() != Status.ACTIVE)
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        String token = jwtService.generateToken(
                customer.getUsername(), "CUSTOMER", customer.getCustomerCode());

        return LoginResponse.builder()
                .accessToken(token)
                .customer(customerMapper.toDto(customer))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getProfile(String customerCode) {
        Customer customer = findByCode(customerCode);
        return customerMapper.toDto(customer);
    }

    @Override
    @Transactional
    public CustomerDto updateProfile(String customerCode, UpdateProfileRequest request) {
        Customer customer = findByCode(customerCode);
        if (StringUtils.hasText(request.getFullName())) {
            customer.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            if (StringUtils.hasText(request.getEmail()) && !request.getEmail().equals(customer.getEmail())) {
                if (customerRepository.existsByEmail(request.getEmail())) {
                    throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
                }
            }
            customer.setEmail(StringUtils.hasText(request.getEmail()) ? request.getEmail() : null);
        }
        return customerMapper.toDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerDto uploadKyc(String customerCode, KycUploadRequest request) {
        Customer customer = findByCode(customerCode);

        if (customer.getKycStatus() == KycStatus.VERIFIED) {
            throw new AppException(ErrorCode.KYC_ALREADY_VERIFIED);
        }

        customer.setIdCardNumber(request.getIdCardNumber());
        customer.setIdCardFrontUrl(request.getIdCardFrontUrl());
        customer.setIdCardBackUrl(request.getIdCardBackUrl());
        customer.setDrivingLicenseNumber(request.getDrivingLicenseNumber());
        customer.setDrivingLicenseImageUrl(request.getDrivingLicenseImageUrl());
        customer.setLicenseClass(request.getLicenseClass());
        customer.setKycStatus(KycStatus.PENDING);

        return customerMapper.toDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void resetPassword(String phone, String newPassword) {
        Customer customer = customerRepository.findByPhone(phone)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));

        customer.setPasswordHash(passwordEncoder.encode(newPassword));
        customerRepository.save(customer);

        log.info("Customer with phone {} has reset password", phone);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CustomerDto> getAllCustomers(
            int page,
            int size,
            KycStatus kycStatus,
            String search,
            LocalDate fromDate,
            LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to = toDate != null ? toDate.atTime(23, 59, 59) : null;
        String normalizedSearch = StringUtils.hasText(search) ? search.trim() : null;
        Page<Customer> customers = customerRepository.searchCustomers(
                normalizedSearch,
                kycStatus,
                from,
                to,
                pageable
        );
        return PagedResponse.<CustomerDto>builder()
                .content(customers.getContent().stream().map(customerMapper::toDto).toList())
                .pageNumber(customers.getNumber())
                .pageSize(customers.getSize())
                .totalElements(customers.getTotalElements())
                .totalPages(customers.getTotalPages())
                .last(customers.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerDetail(String customerCode) {
        return customerMapper.toDto(findByCode(customerCode));
    }

    @Override
    @Transactional
    public CustomerDto reviewKyc(String customerCode, KycReviewRequest request) {
        Customer customer = findByCode(customerCode);

        if (customer.getKycStatus() == KycStatus.VERIFIED) {
            throw new AppException(ErrorCode.KYC_ALREADY_VERIFIED);
        }

        if (request.isApproved()) {
            customer.setKycStatus(KycStatus.VERIFIED);
            customer.setKycRejectionReason(null);
        } else {
            customer.setKycStatus(KycStatus.REJECTED);
            customer.setKycRejectionReason(request.getRejectionReason());
        }

        return customerMapper.toDto(customerRepository.save(customer));
    }

    // ===== Private helpers =====

    private Customer findByCode(String customerCode) {
        return customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }
}
