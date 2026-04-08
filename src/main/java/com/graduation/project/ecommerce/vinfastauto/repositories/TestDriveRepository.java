package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TestDriveRepository extends JpaRepository<TestDrive, Integer> {

    Optional<TestDrive> findByTestDriveCode(String testDriveCode);

    boolean existsByTestDriveCode(String testDriveCode);

    List<TestDrive> findByCustomer_CustomerCode(String customerCode);

    List<TestDrive> findByAssignedEmployee_EmployeeCode(String employeeCode);

    List<TestDrive> findByProduct_ProductCode(String productCode);

    List<TestDrive> findByStatus(TestDriveStatus status);

    Page<TestDrive> findByStatus(TestDriveStatus status, Pageable pageable);

    Page<TestDrive> findAll(Pageable pageable);

    List<TestDrive> findByScheduledDateBetween(LocalDateTime from, LocalDateTime to);

    /**
     * Kiểm tra xem khách hàng đã đặt lịch lái thử sản phẩm này vào ngày này chưa
     */
    @Query("SELECT COUNT(td) > 0 FROM TestDrive td " +
            "WHERE td.customer.customerCode = :customerCode " +
            "AND td.product.productCode = :productCode " +
            "AND DATE(td.scheduledDate) = DATE(:scheduledDate) " +
            "AND (td.status = com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus.PENDING " +
            "OR td.status = com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus.CONFIRMED)")
    boolean existsDuplicateBooking(
            @Param("customerCode") String customerCode,
            @Param("productCode") String productCode,
            @Param("scheduledDate") LocalDateTime scheduledDate
    );
}
