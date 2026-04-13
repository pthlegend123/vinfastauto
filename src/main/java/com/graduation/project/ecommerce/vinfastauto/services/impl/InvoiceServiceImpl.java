package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.InvoiceMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final EmployeeRepository employeeRepository;
    private final InvoiceMapper invoiceMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<InvoiceDto> getAllInvoices(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Invoice> invoices = invoiceRepository.findAll(pageable);
        return PagedResponse.<InvoiceDto>builder()
                .content(invoices.getContent().stream().map(invoiceMapper::toDto).toList())
                .pageNumber(invoices.getNumber())
                .pageSize(invoices.getSize())
                .totalElements(invoices.getTotalElements())
                .totalPages(invoices.getTotalPages())
                .last(invoices.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> getInvoicesByOrder(String orderCode) {
        return invoiceRepository.findByOrder_OrderCode(orderCode).stream()
                .map(invoiceMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto getInvoiceDetail(String invoiceCode) {
        Invoice invoice = invoiceRepository.findByInvoiceCode(invoiceCode)
                .orElseThrow(() -> new AppException(ErrorCode.INVOICE_NOT_FOUND));
        return invoiceMapper.toDto(invoice);
    }

    @Override
    @Transactional
    public InvoiceDto generateInvoice(String employeeCode, GenerateInvoiceRequest request) {
        Order order = orderRepository.findByOrderCode(request.getOrderCode())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.PENDING_DEPOSIT) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_FOR_INVOICE);
        }

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        Invoice invoice = Invoice.builder()
                .invoiceCode(generateInvoiceCode())
                .order(order)
                .creatorEmployee(employee)
                .invoiceType(request.getInvoiceType())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .bankTransactionId(request.getBankTransactionId())
                .transferContent(request.getTransferContent())
                .build();

        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    private String generateInvoiceCode() {
        String code;
        do {
            code = "INV-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (invoiceRepository.existsByInvoiceCode(code));
        return code;
    }
}
