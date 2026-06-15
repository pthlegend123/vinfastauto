package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveUpdateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.TestDriveMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.TestDriveRepository;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import com.graduation.project.ecommerce.vinfastauto.services.TestDriveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TestDriveServiceImpl implements TestDriveService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TestDriveRepository testDriveRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final TestDriveMapper testDriveMapper;
    private final NotificationService notificationService;

    // ===== Customer operations =====

    @Override
    @Transactional
    public TestDriveDto bookTestDrive(String customerCode, TestDriveCreateRequest request) {
        // Validate scheduled date is in the future and at least 1 hour from now
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minimumAllowedTime = now.plusHours(1);

        if (request.getScheduledDate() == null || request.getScheduledDate().isBefore(minimumAllowedTime)) {
            throw new AppException(ErrorCode.TEST_DRIVE_DATE_INVALID);
        }

        // Look up customer
        Customer customer = customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));

        if (customer.getKycStatus() != KycStatus.VERIFIED) {
            throw new AppException(ErrorCode.KYC_NOT_VERIFIED);
        }

        // Check for duplicate booking
        if (testDriveRepository.existsDuplicateBooking(
                customerCode,
                request.getProductCode(),
                request.getScheduledDate())) {
            throw new AppException(ErrorCode.TEST_DRIVE_DUPLICATE_BOOKING);
        }

        // Look up product
        Product product = productRepository.findByProductCode(request.getProductCode())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        // Generate test drive code
        String testDriveCode = generateTestDriveCode();

        // Create and save test drive
        TestDrive testDrive = TestDrive.builder()
                .testDriveCode(testDriveCode)
                .customer(customer)
                .product(product)
                .variantCode(request.getVariantCode())
                .scheduledDate(request.getScheduledDate())
                .location(request.getLocation())
                .expectedDurationMinutes(
                        request.getExpectedDurationMinutes() != null
                                ? request.getExpectedDurationMinutes()
                                : 60
                )
                .note(request.getNote())
                .status(TestDriveStatus.PENDING)
                .build();

        TestDrive savedTestDrive = testDriveRepository.save(testDrive);
        log.info("Booked test drive: {} for customer: {} on product: {}",
                testDriveCode, customerCode, request.getProductCode());
        notificationService.createNotification(customerCode, NotificationType.TEST_DRIVE,
                "Đã ghi nhận lịch lái thử",
                "Lịch lái thử " + testDriveCode + " của bạn đang chờ xác nhận. Thời gian: "
                        + formatDateTime(savedTestDrive.getScheduledDate()) + optionalLocation(savedTestDrive.getLocation()),
                testDriveCode);

        return testDriveMapper.toDto(savedTestDrive);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestDriveDto> getCustomerBookings(String customerCode) {
        List<TestDrive> testDrives = testDriveRepository.findByCustomer_CustomerCode(customerCode);
        return testDrives.stream()
                .map(testDriveMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TestDriveDto getTestDriveByCode(String testDriveCode) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));
        return testDriveMapper.toDto(testDrive);
    }

    @Override
    @Transactional
    public TestDriveDto rescheduleTestDrive(String testDriveCode, TestDriveUpdateRequest request) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        // Only allow rescheduling if status is PENDING
        if (testDrive.getStatus() != TestDriveStatus.PENDING) {
            throw new AppException(ErrorCode.TEST_DRIVE_INVALID_STATUS_TRANSITION);
        }

        // Validate new scheduled date
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minimumAllowedTime = now.plusHours(1);

        if (request.getNewScheduledDate() == null || request.getNewScheduledDate().isBefore(minimumAllowedTime)) {
            throw new AppException(ErrorCode.TEST_DRIVE_DATE_INVALID);
        }

        // Update fields
        testDrive.setScheduledDate(request.getNewScheduledDate());
        if (request.getNote() != null) {
            testDrive.setNote(request.getNote());
        }

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Rescheduled test drive: {} to date: {}", testDriveCode, request.getNewScheduledDate());
        notificationService.createNotification(
                updatedTestDrive.getCustomer().getCustomerCode(),
                NotificationType.TEST_DRIVE,
                "Lịch lái thử đã được dời",
                "Lịch lái thử " + testDriveCode + " đã được dời sang "
                        + formatDateTime(updatedTestDrive.getScheduledDate()) + optionalLocation(updatedTestDrive.getLocation()),
                testDriveCode
        );

        return testDriveMapper.toDto(updatedTestDrive);
    }

    @Override
    @Transactional
    public TestDriveDto cancelTestDrive(String testDriveCode, TestDriveCancelRequest request) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        // Only allow cancellation if status is PENDING or CONFIRMED
        if (testDrive.getStatus() != TestDriveStatus.PENDING
                && testDrive.getStatus() != TestDriveStatus.CONFIRMED) {
            throw new AppException(ErrorCode.TEST_DRIVE_INVALID_STATUS_TRANSITION);
        }

        testDrive.setStatus(TestDriveStatus.CANCELLED);
        testDrive.setCancellationReason(request.getCancellationReason());

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Cancelled test drive: {} with reason: {}", testDriveCode, request.getCancellationReason());

        return testDriveMapper.toDto(updatedTestDrive);
    }

    // ===== Staff operations =====

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TestDriveDto> getAllTestDrives(int page, int size, String status, String testDriveCode, String customerCode, LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size);
        TestDriveStatus statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = TestDriveStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        LocalDateTime from = (fromDate != null) ? fromDate.atStartOfDay() : null;
        LocalDateTime to = (toDate != null) ? toDate.atTime(23, 59, 59) : null;
        Page<TestDrive> testDrivePage = testDriveRepository.searchTestDrives(
                testDriveCode, customerCode, statusEnum, from, to, pageable);

        List<TestDriveDto> content = testDrivePage.getContent().stream()
                .map(testDriveMapper::toDto)
                .toList();

        return PagedResponse.<TestDriveDto>builder()
                .content(content)
                .pageNumber(testDrivePage.getNumber())
                .pageSize(testDrivePage.getSize())
                .totalElements(testDrivePage.getTotalElements())
                .totalPages(testDrivePage.getTotalPages())
                .last(testDrivePage.isLast())
                .build();
    }

    @Override
    @Transactional
    public TestDriveDto confirmTestDrive(String testDriveCode, String assignedEmployeeCode) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        // Only allow confirmation if status is PENDING
        if (testDrive.getStatus() != TestDriveStatus.PENDING) {
            throw new AppException(ErrorCode.TEST_DRIVE_INVALID_STATUS_TRANSITION);
        }

        testDrive.setStatus(TestDriveStatus.CONFIRMED);

        if (assignedEmployeeCode != null && !assignedEmployeeCode.isEmpty()) {
            Employee employee = employeeRepository.findByEmployeeCode(assignedEmployeeCode)
                    .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
            testDrive.setAssignedEmployee(employee);
        }

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Confirmed test drive: {} assigned to employee: {}", testDriveCode, assignedEmployeeCode);

        String customerCode = updatedTestDrive.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.TEST_DRIVE,
                "Lịch lái thử đã được xác nhận",
                "Lịch lái thử " + testDriveCode + " của bạn đã được xác nhận. Thời gian: "
                        + formatDateTime(updatedTestDrive.getScheduledDate()) + optionalLocation(updatedTestDrive.getLocation()),
                testDriveCode);

        return testDriveMapper.toDto(updatedTestDrive);
    }

    @Override
    @Transactional
    public TestDriveDto completeTestDrive(String testDriveCode) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        // Only allow completion if status is CONFIRMED
        if (testDrive.getStatus() != TestDriveStatus.CONFIRMED) {
            throw new AppException(ErrorCode.TEST_DRIVE_INVALID_STATUS_TRANSITION);
        }

        testDrive.setStatus(TestDriveStatus.COMPLETED);

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Completed test drive: {}", testDriveCode);

        String customerCode = updatedTestDrive.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.TEST_DRIVE,
                "Lịch lái thử đã hoàn thành",
                "Lịch lái thử " + testDriveCode + " của bạn đã hoàn thành. Cảm ơn bạn đã trải nghiệm!",
                testDriveCode);

        return testDriveMapper.toDto(updatedTestDrive);
    }

    @Override
    @Transactional
    public TestDriveDto cancelTestDriveByStaff(String testDriveCode, String reason) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        // Only allow cancellation if status is PENDING or CONFIRMED
        if (testDrive.getStatus() != TestDriveStatus.PENDING
                && testDrive.getStatus() != TestDriveStatus.CONFIRMED) {
            throw new AppException(ErrorCode.TEST_DRIVE_INVALID_STATUS_TRANSITION);
        }

        testDrive.setStatus(TestDriveStatus.CANCELLED);
        testDrive.setCancellationReason(reason);

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Staff cancelled test drive: {} with reason: {}", testDriveCode, reason);

        String customerCode = updatedTestDrive.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.TEST_DRIVE,
                "Lịch lái thử đã bị hủy",
                "Lịch lái thử " + testDriveCode + " đã bị hủy. Lý do: " + reason,
                testDriveCode);

        return testDriveMapper.toDto(updatedTestDrive);
    }

    @Override
    @Transactional
    public TestDriveDto reassignEmployee(String testDriveCode, String employeeCode) {
        TestDrive testDrive = testDriveRepository.findByTestDriveCode(testDriveCode)
                .orElseThrow(() -> new AppException(ErrorCode.TEST_DRIVE_NOT_FOUND));

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        testDrive.setAssignedEmployee(employee);

        TestDrive updatedTestDrive = testDriveRepository.save(testDrive);
        log.info("Reassigned test drive: {} to employee: {}", testDriveCode, employeeCode);

        return testDriveMapper.toDto(updatedTestDrive);
    }

    // ===== Helper methods =====

    private String generateTestDriveCode() {
        String code;
        do {
            code = "TDR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (testDriveRepository.existsByTestDriveCode(code));
        return code;
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DATE_TIME_FORMATTER);
    }

    private String optionalLocation(String location) {
        if (location == null || location.isBlank()) {
            return ".";
        }
        return ". Địa điểm: " + location.trim() + ".";
    }
}
