package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.HandoverRescheduleRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.InternalHandoverRescheduleDecisionRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.InternalOrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.OrderStatusHistory;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.HandoverRescheduleStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.OrderMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderStatusHistoryRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import com.graduation.project.ecommerce.vinfastauto.services.InventoryService;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import com.graduation.project.ecommerce.vinfastauto.services.OrderService;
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

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductSkuRepository productSkuRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;
    private final InventoryService inventoryService;
    private final VnpayService vnpayService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderDto> getMyOrders(String customerCode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orders = orderRepository.findByCustomer_CustomerCode(customerCode, pageable);
        return buildPagedResponse(orders);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getMyOrderDetail(String customerCode, String orderCode) {
        Order order = findOrderByCode(orderCode);
        if (!order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional
    public String createOrder(String customerCode, OrderCreateRequest request, String clientIp)
            throws UnsupportedEncodingException {
        Customer customer = customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));

        ProductSku sku = productSkuRepository.findBySku(request.getSku())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .customer(customer)
                .productSku(sku)
                .depositAmount(request.getDepositAmount())
                .totalPrice(request.getTotalPrice())
                .testDriveDate(request.getTestDriveDate())
                .status(OrderStatus.PENDING_DEPOSIT)
                .build();

        Order saved = orderRepository.save(order);
        recordStatusHistory(saved, null, OrderStatus.PENDING_DEPOSIT, "Tạo đơn hàng mới", null);
        notificationService.createNotification(
                customerCode,
                NotificationType.ORDER,
                "Đơn hàng mới được tạo",
                "Đơn hàng " + saved.getOrderCode() + " của bạn đã được tạo thành công. Vui lòng thanh toán đặt cọc.",
                saved.getOrderCode()
        );
        if (saved.getTestDriveDate() != null) {
            notificationService.createNotification(
                    customerCode,
                    NotificationType.TEST_DRIVE,
                    "Đã ghi nhận lịch lái thử",
                    "Đơn hàng " + saved.getOrderCode() + " có lịch lái thử vào "
                            + formatDateTime(saved.getTestDriveDate()) + ".",
                    saved.getOrderCode()
            );
        }
        return vnpayService.createOrderUrl(saved.getDepositAmount().longValueExact(), saved.getOrderCode(), clientIp);
    }

    @Override
    @Transactional(readOnly = true)
    public String createDepositPaymentUrl(String customerCode, String orderCode, String clientIp)
            throws UnsupportedEncodingException {
        Order order = findOrderByCode(orderCode);
        if (!order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (order.getStatus() != OrderStatus.PENDING_DEPOSIT) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }
        String retryTxnRef = generateRetryTxnRef(order.getOrderCode());
        return vnpayService.createOrderUrl(order.getDepositAmount().longValueExact(), retryTxnRef, clientIp);
    }

    @Override
    @Transactional
    public OrderDto cancelMyOrder(String customerCode, String orderCode, OrderCancelRequest request) {
        Order order = findOrderByCode(orderCode);
        if (!order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (order.getStatus() != OrderStatus.PENDING_DEPOSIT && order.getStatus() != OrderStatus.DEPOSIT_PAID) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }

        OrderStatus oldStatus = order.getStatus();
        OrderStatus nextStatus = oldStatus == OrderStatus.DEPOSIT_PAID
                ? OrderStatus.REFUND_PENDING
                : OrderStatus.CANCELLED;
        if (oldStatus == OrderStatus.DEPOSIT_PAID) {
            inventoryService.releaseOne(order.getProductSku().getSku());
        }
        order.setStatus(nextStatus);
        orderRepository.save(order);
        recordStatusHistory(order, oldStatus, nextStatus, request.getReason(), null);
        notificationService.createNotification(
                order.getCustomer().getCustomerCode(),
                NotificationType.ORDER,
                "Yêu cầu hủy đơn hàng đã được ghi nhận",
                nextStatus == OrderStatus.REFUND_PENDING
                        ? "Đơn hàng " + orderCode + " đã đặt cọc và đang chờ xử lý hoàn tiền."
                        : "Đơn hàng " + orderCode + " đã được hủy.",
                orderCode
        );
        Order refreshed = findOrderByCode(orderCode);
        return orderMapper.toDto(refreshed);
    }

    @Override
    @Transactional
    public OrderDto requestHandoverReschedule(
            String customerCode,
            String orderCode,
            HandoverRescheduleRequest request
    ) {
        Order order = findOrderByCode(orderCode);
        if (!order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        validateHandoverRescheduleRequest(order, request.getRequestedHandoverDate());

        order.setRequestedHandoverDate(request.getRequestedHandoverDate());
        order.setHandoverRescheduleReason(normalizeReason(request.getReason()));
        order.setHandoverRescheduleNote(null);
        order.setHandoverRescheduleStatus(HandoverRescheduleStatus.PENDING);
        order.setHandoverRescheduleReviewedAt(null);
        order.setHandoverRescheduleReviewedBy(null);
        Order saved = orderRepository.save(order);

        recordOrderEvent(
                saved,
                "HANDOVER_RESCHEDULE_REQUESTED",
                buildCustomerHandoverRescheduleNote(request),
                null
        );

        notificationService.createNotification(
                saved.getCustomer().getCustomerCode(),
                NotificationType.ORDER,
                "Yêu cầu dời lịch nhận xe đã được ghi nhận",
                "Đơn hàng " + orderCode + " đang chờ nhân viên xác nhận lịch nhận xe mới.",
                orderCode
        );
        return orderMapper.toDto(findOrderByCode(orderCode));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderDto> getAllOrders(
            int page,
            int size,
            OrderStatus status,
            String orderCode,
            String customerQuery,
            String assignedEmployeeCode,
            String skuKeyword,
            LocalDate fromDate,
            LocalDate toDate,
            String employeeCode,
            boolean isManager
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        LocalDateTime from = (fromDate != null) ? fromDate.atStartOfDay() : null;
        LocalDateTime to = (toDate != null) ? toDate.atTime(23, 59, 59) : null;
        String normalizedOrderCode = normalizeFilter(orderCode);
        String normalizedCustomerQuery = normalizeFilter(customerQuery);
        String normalizedAssignedEmployeeCode = normalizeAssignedEmployeeFilter(
                assignedEmployeeCode,
                employeeCode,
                isManager
        );
        String normalizedSkuKeyword = normalizeFilter(skuKeyword);
        Page<Order> orders;
        if (isManager) {
            orders = orderRepository.searchOrdersForManager(
                    normalizedOrderCode,
                    normalizedCustomerQuery,
                    status,
                    from,
                    to,
                    normalizedAssignedEmployeeCode,
                    normalizedSkuKeyword,
                    pageable
            );
        } else {
            orders = orderRepository.searchOrdersForEmployee(
                    employeeCode,
                    normalizedOrderCode,
                    normalizedCustomerQuery,
                    status,
                    from,
                    to,
                    normalizedAssignedEmployeeCode,
                    normalizedSkuKeyword,
                    pageable
            );
        }
        return buildPagedResponse(orders);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderDetail(String orderCode, String employeeCode, boolean isManager) {
        Order order = findOrderByCode(orderCode);
        if (!isManager) {
            boolean isAssignedToMe = order.getAssignedEmployee() != null
                    && order.getAssignedEmployee().getEmployeeCode().equals(employeeCode);
            boolean isUnassigned = order.getAssignedEmployee() == null;
            if (!isAssignedToMe && !isUnassigned) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }
        }
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional
    public OrderDto createShowroomOrder(String employeeCode, InternalOrderCreateRequest request) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        Customer customer = findOrCreateShowroomCustomer(request);
        ProductSku sku = productSkuRepository.findBySku(request.getSku())
                .orElseThrow(() -> new AppException(ErrorCode.SKU_NOT_FOUND));

        BigDecimal totalPrice = request.getTotalPrice() != null
                ? request.getTotalPrice()
                : sku.getVariant().getPrice();
        BigDecimal depositAmount = request.getDepositAmount() != null
                ? request.getDepositAmount()
                : BigDecimal.ZERO;
        validateShowroomAmounts(totalPrice, depositAmount);
        validateHandoverSchedule(OrderStatus.SALES_CONFIRMED, request.getHandoverDate(), request.getHandoverLocation());
        String handoverLocation = normalizeReason(request.getHandoverLocation());

        inventoryService.reserveOne(sku.getSku());

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .customer(customer)
                .assignedEmployee(employee)
                .productSku(sku)
                .depositAmount(depositAmount)
                .totalPrice(totalPrice)
                .handoverDate(request.getHandoverDate())
                .handoverLocation(handoverLocation)
                .status(OrderStatus.SALES_CONFIRMED)
                .build();

        Order saved = orderRepository.save(order);
        String note = StringUtils.hasText(request.getNote())
                ? request.getNote().trim()
                : "Tạo đơn showroom bởi nhân viên: " + employeeCode;
        recordStatusHistory(saved, null, OrderStatus.SALES_CONFIRMED, note, employeeCode);
        notificationService.createNotification(
                customer.getCustomerCode(),
                NotificationType.ORDER,
                "Đơn hàng showroom đã được tạo",
                "Đơn hàng " + saved.getOrderCode() + " đã được tạo tại showroom.",
                saved.getOrderCode()
        );
        if (saved.getHandoverDate() != null) {
            notificationService.createNotification(
                    customer.getCustomerCode(),
                    NotificationType.ORDER,
                    "Lịch nhận xe đã được xác nhận",
                    "Đơn hàng " + saved.getOrderCode() + " có lịch nhận xe vào "
                            + formatDateTime(saved.getHandoverDate()) + "."
                            + optionalHandoverLocation(saved.getHandoverLocation()),
                    saved.getOrderCode()
            );
        }
        return orderMapper.toDto(saved);
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatus(
            String orderCode,
            OrderStatus newStatus,
            LocalDateTime handoverDate,
            String handoverLocation,
            String reason,
            String employeeCode
    ) {
        Order order = findOrderByCode(orderCode);
        OrderStatus oldStatus = order.getStatus();

        validateStatusTransition(order, oldStatus, newStatus);
        validateHandoverSchedule(newStatus, handoverDate, handoverLocation);
        validateRequiredReason(newStatus, reason);

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        applyInventoryForStatusTransition(order, oldStatus, newStatus);
        if (newStatus == OrderStatus.SALES_CONFIRMED) {
            order.setHandoverDate(handoverDate);
            order.setHandoverLocation(normalizeReason(handoverLocation));
        }
        order.setAssignedEmployee(employee);
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        recordStatusHistory(saved, oldStatus, newStatus, buildStatusNote(employeeCode, reason), employeeCode);

        String customerCode = saved.getCustomer().getCustomerCode();
        String statusMessage = getOrderStatusMessage(newStatus);
        notificationService.createNotification(
                customerCode,
                NotificationType.ORDER,
                "Trạng thái đơn hàng đã cập nhật",
                "Đơn hàng " + orderCode + " " + statusMessage,
                orderCode
        );
        if (newStatus == OrderStatus.SALES_CONFIRMED && saved.getHandoverDate() != null) {
            notificationService.createNotification(
                    customerCode,
                    NotificationType.ORDER,
                    "Lịch nhận xe đã được xác nhận",
                    "Đơn hàng " + orderCode + " có lịch nhận xe vào "
                            + formatDateTime(saved.getHandoverDate()) + "."
                            + optionalHandoverLocation(saved.getHandoverLocation()),
                    orderCode
            );
        }

        Order refreshed = findOrderByCode(orderCode);
        return orderMapper.toDto(refreshed);
    }

    @Override
    @Transactional
    public OrderDto reviewHandoverReschedule(
            String orderCode,
            InternalHandoverRescheduleDecisionRequest request,
            String employeeCode,
            boolean isManager
    ) {
        Order order = findOrderByCode(orderCode);
        validateInternalOrderAccess(order, employeeCode, isManager);
        if (order.getHandoverRescheduleStatus() != HandoverRescheduleStatus.PENDING
                || order.getRequestedHandoverDate() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));

        boolean approved = Boolean.TRUE.equals(request.getApproved());
        String note = normalizeReason(request.getNote());
        if (approved) {
            order.setHandoverDate(order.getRequestedHandoverDate());
            order.setHandoverRescheduleStatus(HandoverRescheduleStatus.APPROVED);
        } else {
            order.setHandoverRescheduleStatus(HandoverRescheduleStatus.REJECTED);
        }
        order.setHandoverRescheduleNote(note);
        order.setHandoverRescheduleReviewedAt(LocalDateTime.now());
        order.setHandoverRescheduleReviewedBy(employeeCode);
        order.setAssignedEmployee(employee);
        Order saved = orderRepository.save(order);

        recordOrderEvent(
                saved,
                approved ? "HANDOVER_RESCHEDULE_APPROVED" : "HANDOVER_RESCHEDULE_REJECTED",
                buildInternalHandoverRescheduleNote(employeeCode, approved, note),
                employeeCode
        );
        notificationService.createNotification(
                saved.getCustomer().getCustomerCode(),
                NotificationType.ORDER,
                approved ? "Lịch nhận xe mới đã được xác nhận" : "Yêu cầu dời lịch nhận xe chưa được duyệt",
                approved
                        ? "Đơn hàng " + orderCode + " đã được cập nhật lịch nhận xe mới."
                        : "Đơn hàng " + orderCode + " giữ nguyên lịch nhận xe hiện tại.",
                orderCode
        );
        if (approved && saved.getHandoverDate() != null) {
            notificationService.createNotification(
                    saved.getCustomer().getCustomerCode(),
                    NotificationType.ORDER,
                    "Lịch nhận xe mới đã được xác nhận",
                    "Đơn hàng " + orderCode + " có lịch nhận xe mới vào "
                            + formatDateTime(saved.getHandoverDate()) + "."
                            + optionalHandoverLocation(saved.getHandoverLocation()),
                    orderCode
            );
        }
        return orderMapper.toDto(findOrderByCode(orderCode));
    }

    @Override
    @Transactional
    public OrderDto assignEmployee(String orderCode, String employeeCode) {
        Order order = findOrderByCode(orderCode);
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        order.setAssignedEmployee(employee);
        orderRepository.save(order);
        return orderMapper.toDto(findOrderByCode(orderCode));
    }

    private Order findOrderByCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
    }

    private void recordStatusHistory(
            Order order,
            OrderStatus from,
            OrderStatus to,
            String note,
            String changedByEmployee
    ) {
        String statusLabel = (from != null) ? from.name() + " -> " + to.name() : to.name();
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .status(statusLabel)
                .note(note)
                .changedByEmployee(changedByEmployee)
                .build();
        orderStatusHistoryRepository.save(history);
    }

    private void recordOrderEvent(Order order, String event, String note, String changedByEmployee) {
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .status(event)
                .note(note)
                .changedByEmployee(changedByEmployee)
                .build();
        orderStatusHistoryRepository.save(history);
    }

    private void validateInternalOrderAccess(Order order, String employeeCode, boolean isManager) {
        if (isManager) {
            return;
        }
        boolean isAssignedToMe = order.getAssignedEmployee() != null
                && order.getAssignedEmployee().getEmployeeCode().equals(employeeCode);
        boolean isUnassigned = order.getAssignedEmployee() == null;
        if (!isAssignedToMe && !isUnassigned) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    private void validateHandoverRescheduleRequest(Order order, LocalDateTime requestedHandoverDate) {
        if (order.getStatus() != OrderStatus.SALES_CONFIRMED || order.getHandoverDate() == null) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }
        if (order.getHandoverRescheduleStatus() == HandoverRescheduleStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (requestedHandoverDate == null || requestedHandoverDate.isBefore(LocalDateTime.now())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private String buildCustomerHandoverRescheduleNote(HandoverRescheduleRequest request) {
        String note = "Khách yêu cầu dời lịch nhận xe sang: " + request.getRequestedHandoverDate();
        String reason = normalizeReason(request.getReason());
        if (StringUtils.hasText(reason)) {
            note += ". Lý do: " + reason;
        }
        return note;
    }

    private String buildInternalHandoverRescheduleNote(String employeeCode, boolean approved, String note) {
        String result = (approved ? "Duyệt" : "Từ chối") + " yêu cầu dời lịch nhận xe bởi nhân viên: " + employeeCode;
        if (StringUtils.hasText(note)) {
            result += ". Ghi chú: " + note;
        }
        return result;
    }

    private String buildStatusNote(String employeeCode, String reason) {
        String normalizedReason = normalizeReason(reason);
        if (!StringUtils.hasText(normalizedReason)) {
            return "Cập nhật bởi nhân viên: " + employeeCode;
        }
        return "Cập nhật bởi nhân viên: " + employeeCode + ". Lý do: " + normalizedReason;
    }

    private String normalizeReason(String reason) {
        if (!StringUtils.hasText(reason)) {
            return null;
        }
        return reason.trim();
    }

    private String normalizeFilter(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String normalizeAssignedEmployeeFilter(String assignedEmployeeCode, String employeeCode, boolean isManager) {
        String normalized = normalizeFilter(assignedEmployeeCode);
        if (!StringUtils.hasText(normalized)) {
            return null;
        }

        if ("UNASSIGNED".equalsIgnoreCase(normalized)) {
            return "UNASSIGNED";
        }

        if (!isManager && !employeeCode.equalsIgnoreCase(normalized)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return normalized;
    }

    private void validateRequiredReason(OrderStatus newStatus, String reason) {
        if (newStatus != OrderStatus.CANCELLED && newStatus != OrderStatus.REFUND_PENDING) {
            return;
        }
        if (!StringUtils.hasText(normalizeReason(reason))) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private void validateHandoverSchedule(OrderStatus newStatus, LocalDateTime handoverDate, String handoverLocation) {
        if (newStatus != OrderStatus.SALES_CONFIRMED) {
            return;
        }
        if (newStatus == OrderStatus.SALES_CONFIRMED && handoverDate == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (!StringUtils.hasText(normalizeReason(handoverLocation))) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private String getOrderStatusMessage(OrderStatus status) {
        return switch (status) {
            case DEPOSIT_PAID -> "đã được thanh toán đặt cọc.";
            case SALES_CONFIRMED -> "đã được xác nhận bởi nhân viên kinh doanh.";
            case DELIVERED -> "đã được giao thành công.";
            case CANCELLED -> "đã bị hủy.";
            case REFUND_PENDING -> "đang chờ hoàn tiền.";
            case REFUNDED -> "đã được hoàn tiền.";
            default -> "đã được cập nhật trạng thái.";
        };
    }

    private Customer findOrCreateShowroomCustomer(InternalOrderCreateRequest request) {
        if (StringUtils.hasText(request.getCustomerCode())) {
            return customerRepository.findByCustomerCode(request.getCustomerCode().trim())
                    .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
        }

        if (!StringUtils.hasText(request.getCustomerPhone())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        String phone = request.getCustomerPhone().trim();
        return customerRepository.findByPhone(phone)
                .orElseGet(() -> createShowroomCustomer(request, phone));
    }

    private Customer createShowroomCustomer(InternalOrderCreateRequest request, String phone) {
        if (!StringUtils.hasText(request.getCustomerFullName())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (StringUtils.hasText(request.getCustomerEmail())
                && customerRepository.existsByEmail(request.getCustomerEmail().trim())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        Customer customer = Customer.builder()
                .customerCode(generateCustomerCode())
                .fullName(request.getCustomerFullName().trim())
                .phone(phone)
                .email(StringUtils.hasText(request.getCustomerEmail()) ? request.getCustomerEmail().trim() : null)
                .address(StringUtils.hasText(request.getCustomerAddress()) ? request.getCustomerAddress().trim() : null)
                .isPhoneVerified(false)
                .isEmailVerified(false)
                .build();
        return customerRepository.save(customer);
    }

    private void validateShowroomAmounts(BigDecimal totalPrice, BigDecimal depositAmount) {
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (depositAmount == null || depositAmount.compareTo(BigDecimal.ZERO) < 0
                || depositAmount.compareTo(totalPrice) > 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private void applyInventoryForStatusTransition(Order order, OrderStatus from, OrderStatus to) {
        String sku = order.getProductSku().getSku();
        if (from == OrderStatus.PENDING_DEPOSIT && to == OrderStatus.DEPOSIT_PAID) {
            inventoryService.reserveOne(sku);
            return;
        }
        if (to == OrderStatus.REFUND_PENDING
                && (from == OrderStatus.DEPOSIT_PAID || from == OrderStatus.SALES_CONFIRMED)) {
            inventoryService.releaseOne(sku);
            return;
        }
        if (from == OrderStatus.SALES_CONFIRMED && to == OrderStatus.CANCELLED && !hasPaidSalesInvoice(order)) {
            inventoryService.releaseOne(sku);
            cancelPendingInvoices(order);
        }
    }

    private void validateStatusTransition(Order order, OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.SALES_CONFIRMED && to == OrderStatus.CANCELLED && !hasPaidSalesInvoice(order)) {
            return;
        }

        boolean valid = switch (from) {
            case PENDING_DEPOSIT -> to == OrderStatus.DEPOSIT_PAID || to == OrderStatus.CANCELLED;
            case DEPOSIT_PAID -> to == OrderStatus.SALES_CONFIRMED || to == OrderStatus.REFUND_PENDING;
            case SALES_CONFIRMED -> to == OrderStatus.DELIVERED || to == OrderStatus.REFUND_PENDING;
            case DELIVERED -> false;
            case CANCELLED -> false;
            case REFUND_PENDING -> false;
            case REFUNDED -> false;
        };
        if (!valid) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }
    }

    private boolean hasPaidSalesInvoice(Order order) {
        return invoiceRepository.findByOrder_OrderCode(order.getOrderCode()).stream()
                .anyMatch(invoice -> invoice.getStatus() == InvoiceStatus.PAID
                        && invoice.getInvoiceType() != InvoiceType.REFUND);
    }

    private void cancelPendingInvoices(Order order) {
        List<Invoice> pendingInvoices = invoiceRepository.findByOrder_OrderCode(order.getOrderCode()).stream()
                .filter(invoice -> invoice.getStatus() == InvoiceStatus.PENDING)
                .toList();
        if (pendingInvoices.isEmpty()) {
            return;
        }
        pendingInvoices.forEach(invoice -> invoice.setStatus(InvoiceStatus.CANCELLED));
        invoiceRepository.saveAll(pendingInvoices);
    }

    private PagedResponse<OrderDto> buildPagedResponse(Page<Order> page) {
        return PagedResponse.<OrderDto>builder()
                .content(page.getContent().stream().map(orderMapper::toDto).toList())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private String generateOrderCode() {
        String code;
        do {
            code = "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (orderRepository.existsByOrderCode(code));
        return code;
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }

    private String generateRetryTxnRef(String orderCode) {
        String retryToken = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return orderCode + "-R" + retryToken;
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DATE_TIME_FORMATTER);
    }

    private String optionalHandoverLocation(String location) {
        if (!StringUtils.hasText(location)) {
            return "";
        }
        return " Địa điểm nhận xe: " + location.trim() + ".";
    }
}
