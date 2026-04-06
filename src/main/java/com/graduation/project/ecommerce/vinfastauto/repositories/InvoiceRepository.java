package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    Optional<Invoice> findByInvoiceCode(String invoiceCode);

    boolean existsByInvoiceCode(String invoiceCode);

    List<Invoice> findByOrder_OrderCode(String orderCode);

    List<Invoice> findByCreatorEmployee_EmployeeCode(String employeeCode);

    Optional<Invoice> findByBankTransactionId(String bankTransactionId);

    boolean existsByBankTransactionId(String bankTransactionId);

    List<Invoice> findByInvoiceType(InvoiceType invoiceType);

    List<Invoice> findByStatus(InvoiceStatus status);
}
