package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByUsername(String username);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    List<Employee> findByRole(EmployeeRole role);

    List<Employee> findByStatus(Status status);
}
