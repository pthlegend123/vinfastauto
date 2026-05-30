package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.MaintenanceBooking;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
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
public interface MaintenanceBookingRepository extends JpaRepository<MaintenanceBooking, Integer> {

    Optional<MaintenanceBooking> findByBookingCode(String bookingCode);

    boolean existsByBookingCode(String bookingCode);

    List<MaintenanceBooking> findByCustomer_CustomerCode(String customerCode);

    long countByStatusInAndScheduledDateBetween(
            List<MaintenanceStatus> statuses,
            LocalDateTime from,
            LocalDateTime to);

    @Query("SELECT mb FROM MaintenanceBooking mb WHERE " +
            "(:bookingCode IS NULL OR mb.bookingCode LIKE %:bookingCode%) AND " +
            "(:customerCode IS NULL OR mb.customer.customerCode LIKE %:customerCode%) AND " +
            "(:status IS NULL OR mb.status = :status) AND " +
            "(:fromDate IS NULL OR mb.scheduledDate >= :fromDate) AND " +
            "(:toDate IS NULL OR mb.scheduledDate <= :toDate)")
    Page<MaintenanceBooking> searchBookings(
            @Param("bookingCode") String bookingCode,
            @Param("customerCode") String customerCode,
            @Param("status") MaintenanceStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);
}
