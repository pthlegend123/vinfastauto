package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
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
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByCustomerCode(String customerCode);

    Optional<Customer> findByUsername(String username);

    Optional<Customer> findByPhone(String phone);

    boolean existsByCustomerCode(String customerCode);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    Page<Customer> findByKycStatus(KycStatus kycStatus, Pageable pageable);

    long countByKycStatus(KycStatus kycStatus);

    @Query("""
            SELECT c FROM Customer c
            WHERE (:kycStatus IS NULL OR c.kycStatus = :kycStatus)
              AND (:fromDate IS NULL OR c.createdAt >= :fromDate)
              AND (:toDate IS NULL OR c.createdAt <= :toDate)
              AND (:search IS NULL OR :search = ''
                OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.username, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.email, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.idCardNumber, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.drivingLicenseNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Customer> searchCustomers(
            @Param("search") String search,
            @Param("kycStatus") KycStatus kycStatus,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);

    List<Customer> findByStatus(Status status);
}
