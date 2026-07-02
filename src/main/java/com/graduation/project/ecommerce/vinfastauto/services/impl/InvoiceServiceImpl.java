package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderPaymentSummaryDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.GenerateInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayRefundRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.InvoicePaymentResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.VnpayRefundResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.OrderStatusHistory;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayTransferStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.InvoiceMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderStatusHistoryRepository;
import com.graduation.project.ecommerce.vinfastauto.services.InventoryService;
import com.graduation.project.ecommerce.vinfastauto.services.InvoicePdfService;
import com.graduation.project.ecommerce.vinfastauto.services.InvoiceService;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import com.graduation.project.ecommerce.vinfastauto.services.VnpayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private static final DateTimeFormatter VNPAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Pattern RETRY_TXN_REF_PATTERN = Pattern.compile("^(ORD-[A-Z0-9]+)-R([A-Z0-9]{6})$");

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final EmployeeRepository employeeRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final InvoiceMapper invoiceMapper;
    private final VnpayService vnpayService;
    private final NotificationService notificationService;
    private final InventoryService inventoryService;
    private final InvoicePdfService invoicePdfService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<InvoiceDto> getAllInvoices(
            int page,
            int size,
            String search,
            InvoiceStatus status,
            InvoiceType invoiceType,
            PaymentMethod paymentMethod,
            LocalDate fromDate,
            LocalDate toDate,
            String bankTransactionId
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to = toDate != null ? toDate.atTime(23, 59, 59) : null;
        Page<Invoice> invoices = invoiceRepository.searchInvoices(
                normalizeFilter(search),
                status,
                invoiceType,
                paymentMethod,
                from,
                to,
                normalizeFilter(bankTransactionId),
                pageable
        );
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
    @Transactional(readOnly = true)
    public OrderPaymentSummaryDto getOrderPaymentSummary(String orderCode) {
        Order order = findOrder(orderCode);
        BigDecimal paidAmount = calculatePaidSalesAmount(order);
        BigDecimal remainingAmount = calculateRemainingAmount(order, paidAmount);

        return OrderPaymentSummaryDto.builder()
                .orderCode(order.getOrderCode())
                .customerCode(order.getCustomer().getCustomerCode())
                .customerName(order.getCustomer().getFullName())
                .sku(order.getProductSku().getSku())
                .productName(order.getProductSku().getVariant().getProduct().getName())
                .orderStatus(order.getStatus())
                .depositAmount(order.getDepositAmount())
                .totalPrice(order.getTotalPrice())
                .paidAmount(paidAmount)
                .remainingAmount(remainingAmount)
                .canCreateFinalPayment(canCreateFinalPayment(order, remainingAmount))
                .canCreateDirectPurchase(canCreateDirectPurchase(order, paidAmount, remainingAmount))
                .build();
    }

    @Override
    @Transactional
    public InvoiceDto generateInvoice(String employeeCode, GenerateInvoiceRequest request) {
        Employee employee = findEmployee(employeeCode);
        Order order = findOrder(request.getOrderCode());
        BigDecimal amount = resolveInvoiceAmount(order, request.getInvoiceType(), request.getAmount());
        validateInvoiceCreation(order, request.getInvoiceType(), request.getPaymentMethod(), amount);

        Invoice invoice = buildInvoice(order, employee, request, amount, InvoiceStatus.PAID);
        Invoice saved = invoiceRepository.save(invoice);
        applyPaidInvoiceEffects(order, request.getInvoiceType(), employeeCode);
        return invoiceMapper.toDto(saved);
    }

    @Override
    @Transactional
    public InvoicePaymentResponse generateInvoicePayment(
            String employeeCode,
            GenerateInvoiceRequest request,
            String clientIp) {
        Employee employee = findEmployee(employeeCode);
        Order order = findOrder(request.getOrderCode());
        BigDecimal amount = resolveInvoiceAmount(order, request.getInvoiceType(), request.getAmount());
        validateInvoiceCreation(order, request.getInvoiceType(), request.getPaymentMethod(), amount);

        if (request.getPaymentMethod() == PaymentMethod.CASH) {
            Invoice invoice = buildInvoice(order, employee, request, amount, InvoiceStatus.PAID);
            Invoice saved = invoiceRepository.save(invoice);
            applyPaidInvoiceEffects(order, request.getInvoiceType(), employeeCode);
            return buildPaymentResponse(saved, null);
        }

        if (request.getPaymentMethod() != PaymentMethod.BANK_TRANSFER) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Invoice pendingInvoice = buildInvoice(order, employee, request, amount, InvoiceStatus.PENDING);
        pendingInvoice.setBankTransactionId(null);
        pendingInvoice.setTransferContent("Thanh toán " + request.getInvoiceType() + " cho đơn " + order.getOrderCode());
        Invoice saved = invoiceRepository.save(pendingInvoice);

        String paymentUrl;
        try {
            paymentUrl = vnpayService.createInternalPaymentUrl(
                    amount.longValueExact(),
                    saved.getInvoiceCode(),
                    saved.getTransferContent(),
                    clientIp);
        } catch (UnsupportedEncodingException | ArithmeticException e) {
            log.error("Cannot create internal VNPay url for invoiceCode={}", saved.getInvoiceCode(), e);
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        return buildPaymentResponse(saved, paymentUrl);
    }

    @Override
    @Transactional
    public InvoiceDto refundVnpayDeposit(
            String invoiceCode,
            String employeeCode,
            String clientIp,
            VnpayRefundRequest request) {
        Invoice depositInvoice = invoiceRepository.findByInvoiceCode(invoiceCode)
                .orElseThrow(() -> new AppException(ErrorCode.INVOICE_NOT_FOUND));
        Order order = depositInvoice.getOrder();

        Optional<Invoice> existingRefund = invoiceRepository
                .findFirstByOrder_OrderCodeAndInvoiceTypeAndStatusOrderByCreatedAtDesc(
                        order.getOrderCode(), InvoiceType.REFUND, InvoiceStatus.PAID);
        if (existingRefund.isPresent()) {
            return invoiceMapper.toDto(existingRefund.get());
        }

        validateRefundableDepositInvoice(depositInvoice, order, request);

        String orderCode = depositInvoice.getTransferContent().split(": ")[1];
        Employee employee = findEmployee(employeeCode);
        BigDecimal refundAmount = request.getAmount() != null ? request.getAmount() : depositInvoice.getAmount();
        VnpayRefundResponse refundResponse;
        try {
            refundResponse = vnpayService.refundTransaction(
                    orderCode,
                    refundAmount,
                    depositInvoice.getBankTransactionId(),
                    depositInvoice.getCreatedAt(),
                    employeeCode,
                    clientIp,
                    "02",
                    StringUtils.hasText(request.getReason())
                            ? request.getReason()
                            : "Hoàn tiền cọc đơn hàng " + order.getOrderCode());
        } catch (IOException | ArithmeticException e) {
            log.error("VNPay refund request failed for orderCode={}", order.getOrderCode(), e);
            throw new AppException(ErrorCode.VNPAY_REFUND_FAILED);
        }

        if (!refundResponse.isSuccess()) {
            log.warn("VNPay refund rejected for orderCode={}, responseCode={}, message={}",
                    order.getOrderCode(), refundResponse.getVnpResponseCode(), refundResponse.getVnpMessage());
            throw new AppException(ErrorCode.VNPAY_REFUND_FAILED);
        }

        Invoice refundInvoice = Invoice.builder()
                .invoiceCode(generateInvoiceCode())
                .order(order)
                .creatorEmployee(employee)
                .invoiceType(InvoiceType.REFUND)
                .amount(refundAmount)
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .bankTransactionId(buildRefundTransactionId(refundResponse))
                .transferContent(buildRefundTransferContent(depositInvoice, refundResponse, request))
                .status(InvoiceStatus.PAID)
                .createdAt(LocalDateTime.now())
                .build();

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.REFUNDED);
        orderRepository.save(order);
        recordStatusHistory(order, oldStatus, OrderStatus.REFUNDED,
                "Hoàn tiền VNPay bởi nhân viên: " + employeeCode);

        notificationService.createNotification(order.getCustomer().getCustomerCode(), NotificationType.ORDER,
                "Đơn hàng đã được hoàn tiền",
                "Đơn hàng " + order.getOrderCode() + " đã được hoàn tiền đặt cọc qua VNPay.",
                order.getOrderCode());

        return invoiceMapper.toDto(invoiceRepository.save(refundInvoice));
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportInvoicePdf(String invoiceCode) {
        Invoice invoice = findDetailedInvoice(invoiceCode);
        return invoicePdfService.generate(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCustomerInvoicePdf(String customerCode, String orderCode, String invoiceCode) {
        Invoice invoice = findDetailedInvoice(invoiceCode);
        Order order = invoice.getOrder();
        if (order == null
                || order.getCustomer() == null
                || !order.getOrderCode().equals(orderCode)
                || !order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return invoicePdfService.generate(invoice);
    }

    @Override
    @Transactional
    public VnpayResponse generateVnpayInvoice(VnpayInvoiceRequest request) {
        try {
            Optional<Invoice> invoiceOpt = invoiceRepository.findByInvoiceCode(request.getVnp_TxnRef());
            if (invoiceOpt.isPresent()) {
                return confirmInternalVnpayInvoice(invoiceOpt.get(), request);
            }
            return confirmCustomerDeposit(request);
        } catch (AppException e) {
            log.warn("VNPay invoice confirmation rejected: {}", e.getErrorCode());
            return e.getErrorCode() == ErrorCode.ORDER_NOT_FOUND || e.getErrorCode() == ErrorCode.INVOICE_NOT_FOUND
                    ? VnpayResponse.ORDER_NOT_FOUND
                    : VnpayResponse.UNKNOWN_ERROR;
        } catch (Exception e) {
            log.error("VNPay invoice confirmation failed", e);
            return VnpayResponse.UNKNOWN_ERROR;
        }
    }

    private VnpayResponse confirmInternalVnpayInvoice(Invoice invoice, VnpayInvoiceRequest request) {
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            return VnpayResponse.ORDER_ALREADY_CONFIRMED;
        }
        if (invoice.getStatus() != InvoiceStatus.PENDING) {
            return VnpayResponse.UNKNOWN_ERROR;
        }
        if (!canConfirmPendingInvoice(invoice)) {
            return VnpayResponse.ORDER_INVALID_STATUS;
        }

        BigDecimal vnpayAmount = parseVnpayAmount(request.getVnp_Amount());
        if (invoice.getAmount().compareTo(vnpayAmount) != 0) {
            return VnpayResponse.INVALID_AMOUNT;
        }

        if (!"00".equals(request.getVnp_ResponseCode())) {
            invoice.setStatus(InvoiceStatus.CANCELLED);
            invoice.setTransferContent(request.getVnp_OrderInfo());
            invoiceRepository.save(invoice);
            return VnpayResponse.SUCCESS;
        }

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setBankTransactionId(request.getVnp_TransactionNo());
        invoice.setTransferContent(request.getVnp_OrderInfo());
        invoiceRepository.save(invoice);
        applyPaidInvoiceEffects(invoice.getOrder(), invoice.getInvoiceType(), "VNPay");
        return VnpayResponse.SUCCESS;
    }

    private boolean canConfirmPendingInvoice(Invoice invoice) {
        OrderStatus status = invoice.getOrder().getStatus();
        return switch (invoice.getInvoiceType()) {
            case DEPOSIT -> status == OrderStatus.PENDING_DEPOSIT
                    || canCreateShowroomDepositInvoice(invoice.getOrder(), calculatePaidSalesAmount(invoice.getOrder()));
            case FINAL_PAYMENT -> status == OrderStatus.DEPOSIT_PAID || status == OrderStatus.SALES_CONFIRMED;
            case DIRECT_PURCHASE -> status == OrderStatus.SALES_CONFIRMED;
            case REFUND -> false;
        };
    }

    private VnpayResponse confirmCustomerDeposit(VnpayInvoiceRequest request) {
        String resolvedOrderCode = extractOrderCodeFromTxnRef(request.getVnp_TxnRef());
        Optional<Order> orderOpt = orderRepository.findByOrderCode(resolvedOrderCode);
        if (orderOpt.isEmpty()) {
            return VnpayResponse.ORDER_NOT_FOUND;
        }

        Order order = orderOpt.get();
        if (order.getStatus() != OrderStatus.PENDING_DEPOSIT) {
            return VnpayResponse.ORDER_ALREADY_CONFIRMED;
        }

        BigDecimal vnpayAmount = parseVnpayAmount(request.getVnp_Amount());
        if (order.getDepositAmount().compareTo(vnpayAmount) != 0) {
            return VnpayResponse.INVALID_AMOUNT;
        }

        if ("00".equals(request.getVnp_ResponseCode())) {
            inventoryService.reserveOne(order.getProductSku().getSku());
            OrderStatus oldStatus = order.getStatus();
            order.setStatus(OrderStatus.DEPOSIT_PAID);
            orderRepository.save(order);
            recordStatusHistory(order, oldStatus, OrderStatus.DEPOSIT_PAID, "Thanh toán đặt cọc VNPay");

            Invoice invoice = Invoice.builder()
                    .invoiceCode(generateInvoiceCode())
                    .order(order)
                    .invoiceType(InvoiceType.DEPOSIT)
                    .amount(vnpayAmount)
                    .paymentMethod(PaymentMethod.BANK_TRANSFER)
                    .bankTransactionId(request.getVnp_TransactionNo())
                    .transferContent(request.getVnp_OrderInfo())
                    .status(InvoiceStatus.PAID)
                    .createdAt(parseVnpayPayDate(request.getVnp_PayDate()))
                    .build();
            invoiceRepository.save(invoice);
            notificationService.createNotification(order.getCustomer().getCustomerCode(), NotificationType.ORDER,
                    "Đơn hàng cọc " + VnpayTransferStatus.getMessageByCode(request.getVnp_ResponseCode()),
                    "Đơn hàng " + order.getOrderCode() + " đã thanh toán đặt cọc thành công.",
                    order.getOrderCode());
        }
        return VnpayResponse.SUCCESS;
    }

    private String extractOrderCodeFromTxnRef(String txnRef) {
        if (!StringUtils.hasText(txnRef)) {
            return txnRef;
        }

        Matcher matcher = RETRY_TXN_REF_PATTERN.matcher(txnRef.trim());
        if (matcher.matches()) {
            return matcher.group(1);
        }
        return txnRef.trim();
    }

    private Invoice buildInvoice(
            Order order,
            Employee employee,
            GenerateInvoiceRequest request,
            BigDecimal amount,
            InvoiceStatus status) {
        boolean cash = request.getPaymentMethod() == PaymentMethod.CASH;
        return Invoice.builder()
                .invoiceCode(generateInvoiceCode())
                .order(order)
                .creatorEmployee(employee)
                .invoiceType(request.getInvoiceType())
                .amount(amount)
                .paymentMethod(request.getPaymentMethod())
                .bankTransactionId(cash ? null : request.getBankTransactionId())
                .transferContent(cash ? null : request.getTransferContent())
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private void applyPaidInvoiceEffects(Order order, InvoiceType invoiceType, String actor) {
        if (invoiceType == InvoiceType.DEPOSIT) {
            if (order.getStatus() != OrderStatus.PENDING_DEPOSIT) {
                return;
            }
            inventoryService.reserveOne(order.getProductSku().getSku());
            OrderStatus oldStatus = order.getStatus();
            order.setStatus(OrderStatus.DEPOSIT_PAID);
            orderRepository.save(order);
            recordStatusHistory(order, oldStatus, OrderStatus.DEPOSIT_PAID,
                    "Thanh toán đặt cọc bởi: " + actor);
            notificationService.createNotification(order.getCustomer().getCustomerCode(), NotificationType.ORDER,
                    "Đơn hàng đã đặt cọc",
                    "Đơn hàng " + order.getOrderCode() + " đã được thanh toán đặt cọc.",
                    order.getOrderCode());
            return;
        }

        if ((invoiceType == InvoiceType.FINAL_PAYMENT || invoiceType == InvoiceType.DIRECT_PURCHASE)
                && order.getStatus() != OrderStatus.DELIVERED) {
            OrderStatus oldStatus = order.getStatus();
            order.setStatus(OrderStatus.DELIVERED);
            if (order.getHandoverDate() == null) {
                order.setHandoverDate(LocalDateTime.now());
            }
            orderRepository.save(order);
            recordStatusHistory(order, oldStatus, OrderStatus.DELIVERED,
                    "Tất toán và bàn giao xe bởi: " + actor);
            notificationService.createNotification(order.getCustomer().getCustomerCode(), NotificationType.ORDER,
                    "Đơn hàng đã tất toán và bàn giao",
                    "Đơn hàng " + order.getOrderCode() + " đã được tất toán và bàn giao xe.",
                    order.getOrderCode());
        }
    }

    private void validateInvoiceCreation(
            Order order,
            InvoiceType invoiceType,
            PaymentMethod paymentMethod,
            BigDecimal amount) {
        if (invoiceType == null || invoiceType == InvoiceType.REFUND || paymentMethod == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (paymentMethod == PaymentMethod.CREDIT_CARD) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        BigDecimal paidAmount = calculatePaidSalesAmount(order);
        BigDecimal remainingAmount = calculateRemainingAmount(order, paidAmount);
        switch (invoiceType) {
            case DEPOSIT -> {
                if (!canCreateDepositInvoice(order, paidAmount)
                        || order.getDepositAmount().compareTo(amount) != 0) {
                    throw new AppException(ErrorCode.ORDER_INVALID_STATUS_FOR_INVOICE);
                }
            }
            case FINAL_PAYMENT -> {
                if (!canCreateFinalPayment(order, remainingAmount)
                        || amount.compareTo(remainingAmount) != 0) {
                    throw new AppException(ErrorCode.ORDER_INVALID_STATUS_FOR_INVOICE);
                }
            }
            case DIRECT_PURCHASE -> {
                if (!canCreateDirectPurchase(order, paidAmount, remainingAmount)
                        || amount.compareTo(remainingAmount) != 0) {
                    throw new AppException(ErrorCode.ORDER_INVALID_STATUS_FOR_INVOICE);
                }
            }
            case REFUND -> throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private boolean canCreateDepositInvoice(Order order, BigDecimal paidAmount) {
        if (order.getStatus() == OrderStatus.PENDING_DEPOSIT) {
            return paidAmount.compareTo(BigDecimal.ZERO) == 0;
        }
        return canCreateShowroomDepositInvoice(order, paidAmount);
    }

    private boolean canCreateShowroomDepositInvoice(Order order, BigDecimal paidAmount) {
        return order.getStatus() == OrderStatus.SALES_CONFIRMED
                && order.getDepositAmount().compareTo(BigDecimal.ZERO) > 0
                && paidAmount.compareTo(BigDecimal.ZERO) == 0;
    }

    private BigDecimal resolveInvoiceAmount(Order order, InvoiceType invoiceType, BigDecimal requestedAmount) {
        if (invoiceType == InvoiceType.DEPOSIT) {
            BigDecimal amount = requestedAmount != null && requestedAmount.compareTo(BigDecimal.ZERO) > 0
                    ? requestedAmount
                    : order.getDepositAmount();
            if (order.getDepositAmount().compareTo(amount) != 0) {
                throw new AppException(ErrorCode.INVALID_REQUEST);
            }
            return amount;
        }
        if (invoiceType == InvoiceType.FINAL_PAYMENT || invoiceType == InvoiceType.DIRECT_PURCHASE) {
            return calculateRemainingAmount(order, calculatePaidSalesAmount(order));
        }
        throw new AppException(ErrorCode.INVALID_REQUEST);
    }

    private boolean canCreateFinalPayment(Order order, BigDecimal remainingAmount) {
        return remainingAmount.compareTo(BigDecimal.ZERO) > 0
                && order.getStatus() == OrderStatus.SALES_CONFIRMED;
    }

    private boolean canCreateDirectPurchase(Order order, BigDecimal paidAmount, BigDecimal remainingAmount) {
        return order.getStatus() == OrderStatus.SALES_CONFIRMED
                && paidAmount.compareTo(BigDecimal.ZERO) == 0
                && remainingAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    private BigDecimal calculatePaidSalesAmount(Order order) {
        return invoiceRepository.findByOrder_OrderCode(order.getOrderCode()).stream()
                .filter(invoice -> invoice.getStatus() == InvoiceStatus.PAID)
                .filter(invoice -> invoice.getInvoiceType() != InvoiceType.REFUND)
                .map(Invoice::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateRemainingAmount(Order order, BigDecimal paidAmount) {
        BigDecimal remaining = order.getTotalPrice().subtract(paidAmount);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    private InvoicePaymentResponse buildPaymentResponse(Invoice invoice, String paymentUrl) {
        BigDecimal paidAmount = calculatePaidSalesAmount(invoice.getOrder());
        return InvoicePaymentResponse.builder()
                .invoice(invoiceMapper.toDto(invoice))
                .paymentUrl(paymentUrl)
                .totalPrice(invoice.getOrder().getTotalPrice())
                .paidAmount(paidAmount)
                .remainingAmount(calculateRemainingAmount(invoice.getOrder(), paidAmount))
                .build();
    }

    private Order findOrder(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
    }

    private Invoice findDetailedInvoice(String invoiceCode) {
        return invoiceRepository.findDetailedByInvoiceCode(invoiceCode)
                .orElseThrow(() -> new AppException(ErrorCode.INVOICE_NOT_FOUND));
    }

    private Employee findEmployee(String employeeCode) {
        return employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
    }

    private BigDecimal parseVnpayAmount(String rawAmount) {
        return new BigDecimal(rawAmount)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.UNNECESSARY);
    }

    private LocalDateTime parseVnpayPayDate(String payDate) {
        if (!StringUtils.hasText(payDate)) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(payDate, VNPAY_DATE_FORMATTER);
    }

    private String generateInvoiceCode() {
        String code;
        do {
            code = "INV-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (invoiceRepository.existsByInvoiceCode(code));
        return code;
    }

    private void validateRefundableDepositInvoice(Invoice depositInvoice, Order order, VnpayRefundRequest request) {
        if (depositInvoice.getInvoiceType() != InvoiceType.DEPOSIT
                || depositInvoice.getStatus() != InvoiceStatus.PAID
                || depositInvoice.getPaymentMethod() != PaymentMethod.BANK_TRANSFER
                || !StringUtils.hasText(depositInvoice.getBankTransactionId())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (order.getStatus() != OrderStatus.REFUND_PENDING) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }
        if (StringUtils.hasText(request.getTransactionType()) && !"02".equals(request.getTransactionType())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        BigDecimal refundAmount = request.getAmount() != null ? request.getAmount() : depositInvoice.getAmount();
        if (refundAmount.compareTo(depositInvoice.getAmount()) != 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private String buildRefundTransferContent(
            Invoice depositInvoice,
            VnpayRefundResponse refundResponse,
            VnpayRefundRequest request) {
        String reason = StringUtils.hasText(request.getReason()) ? request.getReason() : "Hoàn tiền cọc VNPay";
        return reason
                + " | OriginalTxn=" + depositInvoice.getBankTransactionId()
                + " | RefundReq=" + refundResponse.getVnpRequestId();
    }

    private String buildRefundTransactionId(VnpayRefundResponse refundResponse) {
        String refundReference = StringUtils.hasText(refundResponse.getVnpTransactionNo())
                ? refundResponse.getVnpTransactionNo()
                : refundResponse.getVnpRequestId();
        return "REFUND-" + refundReference;
    }

    private String normalizeFilter(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private void recordStatusHistory(Order order, OrderStatus from, OrderStatus to, String note) {
        String statusLabel = from.name() + " -> " + to.name();
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .status(statusLabel)
                .note(note)
                .build();
        orderStatusHistoryRepository.save(history);
    }
}
