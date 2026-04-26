package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveUpdateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Service cho TestDrive — quản lý lịch lái thử
 */
public interface TestDriveService {

    // ===== Customer operations =====

    /**
     * Khách hàng đặt lịch lái thử mới
     */
    TestDriveDto bookTestDrive(String customerCode, TestDriveCreateRequest request);

    /**
     * Lấy danh sách lịch lái thử của khách hàng
     */
    List<TestDriveDto> getCustomerBookings(String customerCode);

    /**
     * Lấy chi tiết lịch lái thử theo mã
     */
    TestDriveDto getTestDriveByCode(String testDriveCode);

    /**
     * Khách hàng cập nhật (dời ngày) lịch lái thử
     */
    TestDriveDto rescheduleTestDrive(String testDriveCode, TestDriveUpdateRequest request);

    /**
     * Khách hàng hủy lịch lái thử
     */
    TestDriveDto cancelTestDrive(String testDriveCode, TestDriveCancelRequest request);

    // ===== Staff operations =====

    /**
     * Lấy danh sách lịch lái thử với phân trang (toàn bộ hoặc lọc theo trạng thái và tìm kiếm)
     */
    PagedResponse<TestDriveDto> getAllTestDrives(int page, int size, String status, String testDriveCode, String customerCode, LocalDate fromDate, LocalDate toDate);

    /**
     * Nhân viên xác nhận lịch lái thử
     */
    TestDriveDto confirmTestDrive(String testDriveCode, String assignedEmployeeCode);

    /**
     * Nhân viên hoàn thành lịch lái thử
     */
    TestDriveDto completeTestDrive(String testDriveCode);

    /**
     * Manager/Nhân viên hủy lịch lái thử với lý do
     */
    TestDriveDto cancelTestDriveByStaff(String testDriveCode, String reason);

    /**
     * Manager gán lại nhân viên phụ trách
     */
    TestDriveDto reassignEmployee(String testDriveCode, String employeeCode);
}
