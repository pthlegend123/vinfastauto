package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByUsername(String username);

    Optional<Employee> findByPhone(String phone);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndEmployeeCodeNot(String phone, String employeeCode);

    List<Employee> findByRole(EmployeeRole role);

    List<Employee> findByStatus(Status status);
    long countByStatus(Status status);

    Page<Employee> findAll(Pageable pageable);

    Page<Employee> findByRole(EmployeeRole role, Pageable pageable);

    Page<Employee> findByStatus(Status status, Pageable pageable);

    Page<Employee> findByRoleAndStatus(EmployeeRole role, Status status, Pageable pageable);
}
