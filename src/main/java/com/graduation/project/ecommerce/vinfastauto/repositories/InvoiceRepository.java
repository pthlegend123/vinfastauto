package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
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
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    Optional<Invoice> findByInvoiceCode(String invoiceCode);

    List<Invoice> findByStatusAndPaymentMethodAndCreatedAtBefore(
            InvoiceStatus status,
            PaymentMethod paymentMethod,
            LocalDateTime createdAt);

    @Query("""
            SELECT i FROM Invoice i
            JOIN FETCH i.order o
            JOIN FETCH o.customer c
            JOIN FETCH o.productSku sku
            LEFT JOIN FETCH sku.variant v
            LEFT JOIN FETCH v.product p
            LEFT JOIN FETCH sku.color color
            LEFT JOIN FETCH i.creatorEmployee e
            WHERE i.invoiceCode = :invoiceCode
            """)
    Optional<Invoice> findDetailedByInvoiceCode(@Param("invoiceCode") String invoiceCode);

    boolean existsByInvoiceCode(String invoiceCode);

    List<Invoice> findByOrder_OrderCode(String orderCode);

    Optional<Invoice> findFirstByOrder_OrderCodeAndInvoiceTypeAndStatusOrderByCreatedAtDesc(
            String orderCode,
            InvoiceType invoiceType,
            InvoiceStatus status);

    List<Invoice> findByCreatorEmployee_EmployeeCode(String employeeCode);

    Optional<Invoice> findByBankTransactionId(String bankTransactionId);

    boolean existsByBankTransactionId(String bankTransactionId);

    @Query("""
            SELECT i FROM Invoice i
            LEFT JOIN i.order o
            LEFT JOIN o.customer c
            LEFT JOIN i.creatorEmployee e
            WHERE (:search IS NULL OR :search = ''
                OR LOWER(i.invoiceCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(e.employeeCode, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(e.fullName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(i.bankTransactionId, '')) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:status IS NULL OR i.status = :status)
              AND (:invoiceType IS NULL OR i.invoiceType = :invoiceType)
              AND (:paymentMethod IS NULL OR i.paymentMethod = :paymentMethod)
              AND (:fromDate IS NULL OR i.createdAt >= :fromDate)
              AND (:toDate IS NULL OR i.createdAt <= :toDate)
              AND (:bankTransactionId IS NULL OR LOWER(COALESCE(i.bankTransactionId, ''))
                   LIKE LOWER(CONCAT('%', :bankTransactionId, '%')))
            """)
    Page<Invoice> searchInvoices(
            @Param("search") String search,
            @Param("status") InvoiceStatus status,
            @Param("invoiceType") InvoiceType invoiceType,
            @Param("paymentMethod") PaymentMethod paymentMethod,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("bankTransactionId") String bankTransactionId,
            Pageable pageable);

    List<Invoice> findByInvoiceType(InvoiceType invoiceType);

    List<Invoice> findByStatus(InvoiceStatus status);
}
