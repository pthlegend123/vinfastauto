package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByCustomerCode(String customerCode);

    Optional<Customer> findByUsername(String username);

    Optional<Customer> findByPhone(String phone);

    boolean existsByCustomerCode(String customerCode);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    Page<Customer> findByKycStatus(KycStatus kycStatus, Pageable pageable);

    List<Customer> findByStatus(Status status);
}
