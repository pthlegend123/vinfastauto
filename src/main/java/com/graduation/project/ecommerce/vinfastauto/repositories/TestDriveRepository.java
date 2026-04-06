package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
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

    List<TestDrive> findByScheduledDateBetween(LocalDateTime from, LocalDateTime to);
}
