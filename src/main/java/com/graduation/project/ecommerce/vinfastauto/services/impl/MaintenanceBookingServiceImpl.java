package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.MaintenanceBookingDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AssignTechnicianRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateMaintenanceBookingRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.MaintenanceCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.MaintenanceBooking;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.MaintenanceBookingMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.MaintenanceBookingRepository;
import com.graduation.project.ecommerce.vinfastauto.services.MaintenanceBookingService;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceBookingServiceImpl implements MaintenanceBookingService {

    private final MaintenanceBookingRepository maintenanceBookingRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final MaintenanceBookingMapper maintenanceBookingMapper;
    private final NotificationService notificationService;

    private String generateBookingCode() {
        String code;
        do {
            code = "MNT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (maintenanceBookingRepository.existsByBookingCode(code));
        return code;
    }

    @Override
    @Transactional
    public MaintenanceBookingDto createBooking(String customerCode, CreateMaintenanceBookingRequest request) {
        if (request.getScheduledDate() == null || request.getScheduledDate().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new AppException(ErrorCode.MAINTENANCE_DATE_INVALID);
        }

        Customer customer = customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));

        MaintenanceBooking booking = MaintenanceBooking.builder()
                .bookingCode(generateBookingCode())
                .customer(customer)
                .serviceType(request.getServiceType())
                .showroom(request.getShowroom())
                .scheduledDate(request.getScheduledDate())
                .licensePlate(request.getLicensePlate())
                .vin(request.getVin())
                .mileage(request.getMileage())
                .notes(request.getNotes())
                .status(MaintenanceStatus.PENDING)
                .build();

        MaintenanceBooking saved = maintenanceBookingRepository.save(booking);
        log.info("Maintenance booking created: {}", saved.getBookingCode());
        return maintenanceBookingMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceBookingDto> getMyBookings(String customerCode) {
        return maintenanceBookingRepository.findByCustomer_CustomerCode(customerCode)
                .stream()
                .map(maintenanceBookingMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceBookingDto getBookingByCode(String bookingCode, String customerCode) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (!booking.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return maintenanceBookingMapper.toDto(booking);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto cancelByCustomer(String bookingCode, String customerCode, MaintenanceCancelRequest request) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (!booking.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (booking.getStatus() != MaintenanceStatus.PENDING) {
            throw new AppException(ErrorCode.MAINTENANCE_INVALID_STATUS_TRANSITION);
        }
        booking.setStatus(MaintenanceStatus.CANCELLED);
        booking.setCancellationReason(request != null ? request.getCancellationReason() : null);
        return maintenanceBookingMapper.toDto(maintenanceBookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MaintenanceBookingDto> searchBookings(
            String bookingCode, String customerCode, MaintenanceStatus status,
            LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to = toDate != null ? toDate.atTime(23, 59, 59) : null;

        Page<MaintenanceBooking> page = maintenanceBookingRepository.searchBookings(
                bookingCode, customerCode, status, from, to, pageable);

        return PagedResponse.<MaintenanceBookingDto>builder()
                .content(page.getContent().stream().map(maintenanceBookingMapper::toDto).collect(Collectors.toList()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceBookingDto getBookingDetail(String bookingCode) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        return maintenanceBookingMapper.toDto(booking);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto confirm(String bookingCode) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (booking.getStatus() != MaintenanceStatus.PENDING) {
            throw new AppException(ErrorCode.MAINTENANCE_INVALID_STATUS_TRANSITION);
        }
        booking.setStatus(MaintenanceStatus.CONFIRMED);
        MaintenanceBooking saved = maintenanceBookingRepository.save(booking);

        String customerCode = saved.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.MAINTENANCE,
                "Lịch bảo dưỡng đã được xác nhận",
                "Lịch bảo dưỡng " + bookingCode + " của bạn đã được xác nhận.",
                bookingCode);
        return maintenanceBookingMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto startProgress(String bookingCode) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (booking.getStatus() != MaintenanceStatus.CONFIRMED) {
            throw new AppException(ErrorCode.MAINTENANCE_INVALID_STATUS_TRANSITION);
        }
        booking.setStatus(MaintenanceStatus.IN_PROGRESS);
        MaintenanceBooking saved = maintenanceBookingRepository.save(booking);

        String customerCode = saved.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.MAINTENANCE,
                "Xe đang được bảo dưỡng",
                "Xe của bạn (lịch " + bookingCode + ") đang được thực hiện bảo dưỡng.",
                bookingCode);
        return maintenanceBookingMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto complete(String bookingCode) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (booking.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new AppException(ErrorCode.MAINTENANCE_INVALID_STATUS_TRANSITION);
        }
        booking.setStatus(MaintenanceStatus.COMPLETED);
        MaintenanceBooking saved = maintenanceBookingRepository.save(booking);

        String customerCode = saved.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.MAINTENANCE,
                "Bảo dưỡng hoàn tất",
                "Xe của bạn (lịch " + bookingCode + ") đã được bảo dưỡng xong. Cảm ơn bạn đã tin tưởng VinFast!",
                bookingCode);
        return maintenanceBookingMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto cancelByStaff(String bookingCode, MaintenanceCancelRequest request) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        if (booking.getStatus() != MaintenanceStatus.PENDING && booking.getStatus() != MaintenanceStatus.CONFIRMED) {
            throw new AppException(ErrorCode.MAINTENANCE_INVALID_STATUS_TRANSITION);
        }
        booking.setStatus(MaintenanceStatus.CANCELLED);
        booking.setCancellationReason(request != null ? request.getCancellationReason() : null);
        MaintenanceBooking saved = maintenanceBookingRepository.save(booking);

        String customerCode = saved.getCustomer().getCustomerCode();
        notificationService.createNotification(customerCode, NotificationType.MAINTENANCE,
                "Lịch bảo dưỡng đã bị hủy",
                "Lịch bảo dưỡng " + bookingCode + " của bạn đã bị hủy bởi nhân viên VinFast.",
                bookingCode);
        return maintenanceBookingMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MaintenanceBookingDto assignTechnician(String bookingCode, AssignTechnicianRequest request) {
        MaintenanceBooking booking = maintenanceBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new AppException(ErrorCode.MAINTENANCE_NOT_FOUND));
        Employee technician = employeeRepository.findByEmployeeCode(request.getTechnicianCode())
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        booking.setTechnician(technician);
        return maintenanceBookingMapper.toDto(maintenanceBookingRepository.save(booking));
    }
}
