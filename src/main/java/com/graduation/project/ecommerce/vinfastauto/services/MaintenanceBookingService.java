package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.MaintenanceBookingDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AssignTechnicianRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateMaintenanceBookingRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.MaintenanceCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceBookingService {

    MaintenanceBookingDto createBooking(String customerCode, CreateMaintenanceBookingRequest request);

    List<MaintenanceBookingDto> getMyBookings(String customerCode);

    MaintenanceBookingDto getBookingByCode(String bookingCode, String customerCode);

    MaintenanceBookingDto cancelByCustomer(String bookingCode, String customerCode, MaintenanceCancelRequest request);

    PagedResponse<MaintenanceBookingDto> searchBookings(
            String bookingCode,
            String customerCode,
            MaintenanceStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable);

    MaintenanceBookingDto getBookingDetail(String bookingCode);

    MaintenanceBookingDto confirm(String bookingCode);

    MaintenanceBookingDto startProgress(String bookingCode);

    MaintenanceBookingDto complete(String bookingCode);

    MaintenanceBookingDto cancelByStaff(String bookingCode, MaintenanceCancelRequest request);

    MaintenanceBookingDto assignTechnician(String bookingCode, AssignTechnicianRequest request);
}
