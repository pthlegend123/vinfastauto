package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.EmployeeMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;
    private final JwtService jwtService;

    @Override
    @Transactional
    public EmployeeDto register(EmployeeRegisterRequest request) {
        if (employeeRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        if (employeeRepository.existsByPhone(request.getPhone()))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);

        Employee employee = Employee.builder()
                .employeeCode(generateEmployeeCode())
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(request.getRole())
                .build();

        return employeeMapper.toDto(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeLoginResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getPassword(), employee.getPasswordHash()))
            throw new AppException(ErrorCode.WRONG_PASSWORD);

        if (employee.getStatus() != Status.ACTIVE)
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        // role = "SALES" hoặc "MANAGER" — đúng tên Spring Security authority
        String token = jwtService.generateToken(
                employee.getUsername(), employee.getRole().name(), employee.getEmployeeCode());

        return EmployeeLoginResponse.builder()
                .accessToken(token)
                .employee(employeeMapper.toDto(employee))
                .build();
    }

    private String generateEmployeeCode() {
        String code;
        do {
            code = "EMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (employeeRepository.existsByEmployeeCode(code));
        return code;
    }
}
