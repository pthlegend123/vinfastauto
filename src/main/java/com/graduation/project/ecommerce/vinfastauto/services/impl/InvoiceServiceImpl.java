package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.enums.*;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.InvoiceMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import com.graduation.project.ecommerce.vinfastauto.services.VnpayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final EmployeeRepository employeeRepository;
    private final InvoiceMapper invoiceMapper;
    private final VnpayService vnpayService;
    private final NotificationService notificationService;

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
                .createdAt(LocalDateTime.now())
                .build();

        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional
    public VnpayResponse generateVnpayInvoice(VnpayInvoiceRequest request) {
        try{
            Optional<Order> orderOpt = orderRepository.findByOrderCode(request.getVnp_TxnRef());
            if (orderOpt.isEmpty()) {
                return VnpayResponse.ORDER_NOT_FOUND;
            }
            Order order = orderOpt.get();
            if(order.getStatus() == OrderStatus.DEPOSIT_PAID){
                return VnpayResponse.ORDER_ALREADY_CONFIRMED;
            }
            long amount = Long.parseLong(request.getVnp_Amount());
            DecimalFormat df = new DecimalFormat("0.00");
            BigDecimal vnpayAmount = new BigDecimal(df.format(amount / 100));
            if(order.getDepositAmount().compareTo(vnpayAmount) != 0){
                return VnpayResponse.INVALID_AMOUNT;
            }
            if("00".equals(request.getVnp_ResponseCode())){
                order.setStatus(OrderStatus.DEPOSIT_PAID);
                orderRepository.save(order);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                Invoice invoice = Invoice.builder()
                        .invoiceCode(generateInvoiceCode())
                        .order(order)
                        .invoiceType(InvoiceType.DEPOSIT)
                        .amount(vnpayAmount)
                        .paymentMethod(PaymentMethod.BANK_TRANSFER)
                        .bankTransactionId(request.getVnp_TransactionNo())
                        .transferContent(request.getVnp_OrderInfo())
                        .status(InvoiceStatus.PAID)
                        .createdAt(LocalDateTime.parse(request.getVnp_PayDate(), formatter))
                        .build();
                invoiceRepository.save(invoice);
                notificationService.createNotification(order.getCustomer().getCustomerCode(), NotificationType.ORDER,
                        "Đơn hàng cọc " + VnpayTransferStatus.getMessageByCode(request.getVnp_ResponseCode()),
                        "Đơn hàng " + order.getOrderCode() + " của bạn đã cọc tạo "+ VnpayTransferStatus.getMessageByCode(request.getVnp_ResponseCode()) + ".",
                        order.getOrderCode());
            }
            return VnpayResponse.SUCCESS;
        } catch (Exception e){
            return VnpayResponse.UNKNOWN_ERROR;
        }
    }

    private String generateInvoiceCode() {
        String code;
        do {
            code = "INV-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (invoiceRepository.existsByInvoiceCode(code));
        return code;
    }
}
