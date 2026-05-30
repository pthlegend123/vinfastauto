package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateEmployeeRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.EmployeeMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeDto> getAllEmployees(int page, int size, String role, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        EmployeeRole roleFilter = parseRole(role);
        Status statusFilter = parseStatus(status);

        Page<Employee> employeePage;
        if (roleFilter != null && statusFilter != null) {
            employeePage = employeeRepository.findByRoleAndStatus(roleFilter, statusFilter, pageable);
        } else if (roleFilter != null) {
            employeePage = employeeRepository.findByRole(roleFilter, pageable);
        } else if (statusFilter != null) {
            employeePage = employeeRepository.findByStatus(statusFilter, pageable);
        } else {
            employeePage = employeeRepository.findAll(pageable);
        }

        return PagedResponse.<EmployeeDto>builder()
                .content(employeePage.getContent().stream().map(employeeMapper::toDto).toList())
                .pageNumber(employeePage.getNumber())
                .pageSize(employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages(employeePage.getTotalPages())
                .last(employeePage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto getEmployeeByCode(String employeeCode) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeDto updateEmployee(String employeeCode, UpdateEmployeeRequest request) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        if (request.getPhone() != null && !request.getPhone().equals(employee.getPhone())) {
            if (employeeRepository.existsByPhoneAndEmployeeCodeNot(request.getPhone(), employeeCode))
                throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);
            employee.setPhone(request.getPhone());
        }
        if (request.getFullName() != null) employee.setFullName(request.getFullName());
        if (request.getEmail() != null) employee.setEmail(request.getEmail());
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank())
            employee.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));

        return employeeMapper.toDto(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public void deactivateEmployee(String employeeCode) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        if (employee.getStatus() == Status.INACTIVE)
            throw new AppException(ErrorCode.INVALID_REQUEST);
        employee.setStatus(Status.INACTIVE);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void activateEmployee(String employeeCode) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        if (employee.getStatus() == Status.ACTIVE)
            throw new AppException(ErrorCode.INVALID_REQUEST);
        employee.setStatus(Status.ACTIVE);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void changePassword(String employeeCode, String currentPassword, String newPassword) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        if (!passwordEncoder.matches(currentPassword, employee.getPasswordHash()))
            throw new AppException(ErrorCode.WRONG_PASSWORD);

        employee.setPasswordHash(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);

        log.info("Employee {} has changed password", employeeCode);
    }

    @Override
    @Transactional
    public void resetForgotPassword(String phone, String newPassword) {
        Employee employee = employeeRepository.findByPhone(phone)
                .orElseThrow(() -> new AppException(ErrorCode.PHONE_NOT_REGISTERED));

        if (employee.getStatus() != Status.ACTIVE)
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        employee.setPasswordHash(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);

        log.info("Employee {} reset password via forgot-password OTP", employee.getEmployeeCode());
    }

    @Override
    @Transactional
    public void forceChangePassword(String employeeCode, String newPassword) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        employee.setPasswordHash(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);
        log.info("Manager force-reset password for employee {}", employeeCode);
    }

    private EmployeeRole parseRole(String role) {
        if (role == null || role.isBlank()) return null;
        try {
            return EmployeeRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Status parseStatus(String status) {
        if (status == null || status.isBlank()) return null;
        try {
            return Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String generateEmployeeCode() {
        String code;
        do {
            code = "EMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (employeeRepository.existsByEmployeeCode(code));
        return code;
    }
}
