package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.services.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }
}
