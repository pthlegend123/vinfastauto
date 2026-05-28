package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.OrderStatusHistory;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.OrderMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderStatusHistoryRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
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

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductSkuRepository productSkuRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;
    private final VnpayService  vnpayService;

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
    public String createOrder(String customerCode, OrderCreateRequest request, String clientIp) throws UnsupportedEncodingException {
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
        recordStatusHistory(saved, null, OrderStatus.PENDING_DEPOSIT, "Tạo đơn hàng mới");
        notificationService.createNotification(customerCode, NotificationType.ORDER,
                "Đơn hàng mới được tạo",
                "Đơn hàng " + saved.getOrderCode() + " của bạn đã được tạo thành công. Vui lòng thanh toán đặt cọc.",
                saved.getOrderCode());
        return vnpayService.createOrderUrl(saved.getDepositAmount().longValueExact(), saved.getOrderCode(), clientIp);
    }

    @Override
    @Transactional
    public OrderDto cancelMyOrder(String customerCode, String orderCode, OrderCancelRequest request) {
        Order order = findOrderByCode(orderCode);
        if (!order.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (order.getStatus() != OrderStatus.PENDING_DEPOSIT) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        recordStatusHistory(order, oldStatus, OrderStatus.CANCELLED, request.getReason());
        Order refreshed = findOrderByCode(orderCode);
        return orderMapper.toDto(refreshed);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderDto> getAllOrders(int page, int size, OrderStatus status, String orderCode, String customerCode, LocalDate fromDate, LocalDate toDate, String employeeCode, boolean isManager) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        LocalDateTime from = (fromDate != null) ? fromDate.atStartOfDay() : null;
        LocalDateTime to = (toDate != null) ? toDate.atTime(23, 59, 59) : null;
        Page<Order> orders;
        if (isManager) {
            orders = orderRepository.searchOrdersForManager(orderCode, customerCode, status, from, to, pageable);
        } else {
            orders = orderRepository.searchOrdersForEmployee(employeeCode, orderCode, customerCode, status, from, to, pageable);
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
    public OrderDto updateOrderStatus(String orderCode, OrderStatus newStatus, String employeeCode) {
        Order order = findOrderByCode(orderCode);
        OrderStatus oldStatus = order.getStatus();

        validateStatusTransition(oldStatus, newStatus);

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new AppException(ErrorCode.EMPLOYEE_NOT_FOUND));
        order.setAssignedEmployee(employee);
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        recordStatusHistory(saved, oldStatus, newStatus, "Cập nhật bởi nhân viên: " + employeeCode);

        String customerCode = saved.getCustomer().getCustomerCode();
        String statusMessage = getOrderStatusMessage(newStatus);
        notificationService.createNotification(customerCode, NotificationType.ORDER,
                "Trạng thái đơn hàng đã cập nhật",
                "Đơn hàng " + orderCode + " " + statusMessage,
                orderCode);

        Order refreshed = findOrderByCode(orderCode);
        return orderMapper.toDto(refreshed);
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

    // ===== Private helpers =====

    private Order findOrderByCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
    }

    private void recordStatusHistory(Order order, OrderStatus from, OrderStatus to, String note) {
        String statusLabel = (from != null)
                ? from.name() + " → " + to.name()
                : to.name();
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .status(statusLabel)
                .note(note)
                .build();
        orderStatusHistoryRepository.save(history);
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

    private void validateStatusTransition(OrderStatus from, OrderStatus to) {
        boolean valid = switch (from) {
            case PENDING_DEPOSIT -> to == OrderStatus.DEPOSIT_PAID || to == OrderStatus.CANCELLED;
            case DEPOSIT_PAID -> to == OrderStatus.SALES_CONFIRMED || to == OrderStatus.CANCELLED;
            case SALES_CONFIRMED -> to == OrderStatus.DELIVERED || to == OrderStatus.CANCELLED;
            case DELIVERED -> false;
            case CANCELLED -> false;
            case REFUND_PENDING -> to == OrderStatus.REFUNDED;
            case REFUNDED -> false;
        };
        if (!valid) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);
        }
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
}
