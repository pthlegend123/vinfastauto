package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PendingInvoicePaymentExpirationService {

    private static final Duration PAYMENT_TIMEOUT = Duration.ofMinutes(15);

    private final InvoiceRepository invoiceRepository;

    @Scheduled(fixedDelayString = "${app.invoice.pending-vnpay-expiration-check-ms:60000}")
    @Transactional
    public void expirePendingVnpayInvoices() {
        LocalDateTime cutoff = LocalDateTime.now().minus(PAYMENT_TIMEOUT);
        List<Invoice> expiredInvoices = invoiceRepository.findByStatusAndPaymentMethodAndCreatedAtBefore(
                InvoiceStatus.PENDING,
                PaymentMethod.BANK_TRANSFER,
                cutoff);
        if (expiredInvoices.isEmpty()) {
            return;
        }

        expiredInvoices.forEach(invoice -> invoice.setStatus(InvoiceStatus.CANCELLED));
        invoiceRepository.saveAll(expiredInvoices);
        log.info("Cancelled {} expired pending VNPay invoices", expiredInvoices.size());
    }
}
