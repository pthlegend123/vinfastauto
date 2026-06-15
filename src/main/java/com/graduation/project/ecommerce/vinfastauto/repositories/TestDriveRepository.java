package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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

    long countByStatus(TestDriveStatus status);

    long countByStatusInAndScheduledDateBetween(
            List<TestDriveStatus> statuses,
            LocalDateTime from,
            LocalDateTime to);

    Page<TestDrive> findByStatus(TestDriveStatus status, Pageable pageable);

    Page<TestDrive> findAll(Pageable pageable);

    List<TestDrive> findByScheduledDateBetween(LocalDateTime from, LocalDateTime to);

    @EntityGraph(attributePaths = {"customer", "product"})
    List<TestDrive> findByStatusInAndScheduledDateBetween(
            List<TestDriveStatus> statuses,
            LocalDateTime from,
            LocalDateTime to);

    @Query("SELECT td FROM TestDrive td WHERE " +
            "(td.assignedEmployee.employeeCode = :employeeCode OR td.assignedEmployee IS NULL)")
    Page<TestDrive> findVisibleToEmployee(
            @Param("employeeCode") String employeeCode,
            Pageable pageable);

    @Query("SELECT td FROM TestDrive td WHERE td.status = :status " +
            "AND (td.assignedEmployee.employeeCode = :employeeCode OR td.assignedEmployee IS NULL)")
    Page<TestDrive> findByStatusVisibleToEmployee(
            @Param("status") TestDriveStatus status,
            @Param("employeeCode") String employeeCode,
            Pageable pageable);

    /**
     * Kiểm tra xem khách hàng đã đặt lịch lái thử sản phẩm này vào ngày này chưa
     */
    @Query("SELECT td FROM TestDrive td WHERE " +
            "(:testDriveCode IS NULL OR td.testDriveCode = :testDriveCode) AND " +
            "(:customerCode IS NULL OR td.customer.customerCode = :customerCode) AND " +
            "(:status IS NULL OR td.status = :status) AND " +
            "(:fromDate IS NULL OR td.scheduledDate >= :fromDate) AND " +
            "(:toDate IS NULL OR td.scheduledDate <= :toDate)")
    Page<TestDrive> searchTestDrives(
            @Param("testDriveCode") String testDriveCode,
            @Param("customerCode") String customerCode,
            @Param("status") TestDriveStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);

    @Query("SELECT td.product.productCode, td.product.name, COUNT(td) " +
            "FROM TestDrive td GROUP BY td.product.productCode, td.product.name ORDER BY COUNT(td) DESC")
    List<Object[]> testDriveCountByProduct();

    @Query("SELECT td.assignedEmployee.employeeCode, td.assignedEmployee.fullName, COUNT(td) " +
            "FROM TestDrive td WHERE td.assignedEmployee IS NOT NULL " +
            "GROUP BY td.assignedEmployee.employeeCode, td.assignedEmployee.fullName ORDER BY COUNT(td) DESC")
    List<Object[]> testDriveCountByEmployee();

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
