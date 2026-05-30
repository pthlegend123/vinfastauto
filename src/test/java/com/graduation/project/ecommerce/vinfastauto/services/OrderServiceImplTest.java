package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.HandoverRescheduleRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.InternalHandoverRescheduleDecisionRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import com.graduation.project.ecommerce.vinfastauto.enums.HandoverRescheduleStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.OrderMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderStatusHistoryRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.OrderServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private InvoiceRepository invoiceRepository;
    @Mock private ProductSkuRepository productSkuRepository;
    @Mock private OrderStatusHistoryRepository orderStatusHistoryRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private NotificationService notificationService;
    @Mock private InventoryService inventoryService;
    @Mock private VnpayService vnpayService;

    @InjectMocks private OrderServiceImpl orderService;

    private Order showroomOrder() {
        Customer customer = Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyen Van A")
                .phone("0900000000")
                .build();
        ProductSku sku = ProductSku.builder().sku("SKU-1").stockQuantity(1).build();
        return Order.builder()
                .orderCode("ORD-1")
                .customer(customer)
                .productSku(sku)
                .depositAmount(BigDecimal.ZERO)
                .totalPrice(BigDecimal.valueOf(1_000_000_000L))
                .status(OrderStatus.SALES_CONFIRMED)
                .build();
    }

    private Order pendingDepositOrder() {
        Customer customer = Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyen Van A")
                .phone("0900000000")
                .build();
        ProductSku sku = ProductSku.builder().sku("SKU-1").stockQuantity(1).build();
        return Order.builder()
                .orderCode("ORD-1")
                .customer(customer)
                .productSku(sku)
                .depositAmount(BigDecimal.valueOf(100_000_000L))
                .totalPrice(BigDecimal.valueOf(1_000_000_000L))
                .status(OrderStatus.PENDING_DEPOSIT)
                .build();
    }

    private Order salesConfirmedOrderWithHandoverDate() {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.SALES_CONFIRMED);
        order.setHandoverDate(LocalDateTime.now().plusDays(2));
        return order;
    }

    private Employee employee() {
        return Employee.builder()
                .employeeCode("EMP-1")
                .fullName("Sale")
                .role(EmployeeRole.SALES)
                .build();
    }

    @Test
    @DisplayName("createDepositPaymentUrl_pendingDepositOrder_returnsVnpayUrl")
    void createDepositPaymentUrl_pendingDepositOrder_returnsVnpayUrl() throws Exception {
        Order order = pendingDepositOrder();
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(vnpayService.createOrderUrl(anyLong(), any(), any()))
                .thenReturn("https://vnpay.test/pay");

        String paymentUrl = orderService.createDepositPaymentUrl("CUS-1", "ORD-1", "127.0.0.1");

        assertThat(paymentUrl).isEqualTo("https://vnpay.test/pay");
        verify(vnpayService).createOrderUrl(
                eq(100_000_000L),
                argThat(txnRef -> txnRef != null && txnRef.startsWith("ORD-1-R")),
                argThat(ip -> "127.0.0.1".equals(ip))
        );
    }

    @Test
    @DisplayName("createDepositPaymentUrl_nonPendingOrder_throwsInvalidTransition")
    void createDepositPaymentUrl_nonPendingOrder_throwsInvalidTransition() throws Exception {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.DEPOSIT_PAID);
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.createDepositPaymentUrl("CUS-1", "ORD-1", "127.0.0.1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);

        verify(vnpayService, never()).createOrderUrl(anyLong(), any(), any());
    }

    @Test
    @DisplayName("createDepositPaymentUrl_otherCustomer_throwsUnauthorized")
    void createDepositPaymentUrl_otherCustomer_throwsUnauthorized() throws Exception {
        Order order = pendingDepositOrder();
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.createDepositPaymentUrl("CUS-OTHER", "ORD-1", "127.0.0.1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.UNAUTHORIZED);

        verify(vnpayService, never()).createOrderUrl(anyLong(), any(), any());
    }

    @Test
    @DisplayName("updateOrderStatus_salesConfirmedUnpaidToCancelled_releasesStockAndCancelsPendingInvoice")
    void updateOrderStatus_salesConfirmedUnpaidToCancelled_releasesStockAndCancelsPendingInvoice() {
        Order order = showroomOrder();
        Invoice pendingInvoice = Invoice.builder()
                .invoiceCode("INV-1")
                .order(order)
                .invoiceType(InvoiceType.DIRECT_PURCHASE)
                .amount(order.getTotalPrice())
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .status(InvoiceStatus.PENDING)
                .build();
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmployeeCode("EMP-1")).thenReturn(Optional.of(employee()));
        when(invoiceRepository.findByOrder_OrderCode("ORD-1"))
                .thenReturn(List.of(pendingInvoice), List.of(pendingInvoice), List.of(pendingInvoice));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(OrderDto.builder().orderCode("ORD-1").build());

        OrderDto result = orderService.updateOrderStatus("ORD-1", OrderStatus.CANCELLED, null, "Khách đổi ý hủy", "EMP-1");

        assertThat(result.getOrderCode()).isEqualTo("ORD-1");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(pendingInvoice.getStatus()).isEqualTo(InvoiceStatus.CANCELLED);
        verify(inventoryService).releaseOne("SKU-1");
        verify(invoiceRepository).saveAll(List.of(pendingInvoice));
    }

    @Test
    @DisplayName("updateOrderStatus_salesConfirmedPaidToCancelled_throwsInvalidTransition")
    void updateOrderStatus_salesConfirmedPaidToCancelled_throwsInvalidTransition() {
        Order order = showroomOrder();
        Invoice paidInvoice = Invoice.builder()
                .invoiceCode("INV-1")
                .order(order)
                .invoiceType(InvoiceType.DIRECT_PURCHASE)
                .amount(order.getTotalPrice())
                .paymentMethod(PaymentMethod.CASH)
                .status(InvoiceStatus.PAID)
                .build();
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(invoiceRepository.findByOrder_OrderCode("ORD-1")).thenReturn(List.of(paidInvoice));

        assertThatThrownBy(() -> orderService.updateOrderStatus("ORD-1", OrderStatus.CANCELLED, null, "Khách đổi ý hủy", "EMP-1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);

        verify(inventoryService, never()).releaseOne(any());
    }

    @Test
    @DisplayName("updateOrderStatus_refundPendingWithoutReason_throwsInvalidRequest")
    void updateOrderStatus_refundPendingWithoutReason_throwsInvalidRequest() {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.DEPOSIT_PAID);
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus("ORD-1", OrderStatus.REFUND_PENDING, null, "   ", "EMP-1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        verify(employeeRepository, never()).findByEmployeeCode(any());
    }

    @Test
    @DisplayName("updateOrderStatus_salesConfirmedWithHandoverDate_setsHandoverDate")
    void updateOrderStatus_salesConfirmedWithHandoverDate_setsHandoverDate() {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.DEPOSIT_PAID);
        LocalDateTime handoverDate = LocalDateTime.of(2026, 6, 1, 9, 30);
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmployeeCode("EMP-1")).thenReturn(Optional.of(employee()));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(OrderDto.builder().orderCode("ORD-1").handoverDate(handoverDate).build());

        OrderDto result = orderService.updateOrderStatus("ORD-1", OrderStatus.SALES_CONFIRMED, handoverDate, null, "EMP-1");

        assertThat(result.getHandoverDate()).isEqualTo(handoverDate);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SALES_CONFIRMED);
        assertThat(order.getHandoverDate()).isEqualTo(handoverDate);
    }

    @Test
    @DisplayName("updateOrderStatus_salesConfirmedWithoutHandoverDate_throwsInvalidRequest")
    void updateOrderStatus_salesConfirmedWithoutHandoverDate_throwsInvalidRequest() {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.DEPOSIT_PAID);
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus("ORD-1", OrderStatus.SALES_CONFIRMED, null, null, "EMP-1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        verify(employeeRepository, never()).findByEmployeeCode(any());
    }

    @Test
    @DisplayName("requestHandoverReschedule_salesConfirmedOrder_setsPendingRequest")
    void requestHandoverReschedule_salesConfirmedOrder_setsPendingRequest() {
        Order order = salesConfirmedOrderWithHandoverDate();
        LocalDateTime requestedDate = LocalDateTime.now().plusDays(5);
        HandoverRescheduleRequest request = new HandoverRescheduleRequest();
        request.setRequestedHandoverDate(requestedDate);
        request.setReason("Bận lịch cá nhân");
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(OrderDto.builder()
                .orderCode("ORD-1")
                .requestedHandoverDate(requestedDate)
                .handoverRescheduleStatus(HandoverRescheduleStatus.PENDING)
                .build());

        OrderDto result = orderService.requestHandoverReschedule("CUS-1", "ORD-1", request);

        assertThat(result.getHandoverRescheduleStatus()).isEqualTo(HandoverRescheduleStatus.PENDING);
        assertThat(order.getRequestedHandoverDate()).isEqualTo(requestedDate);
        assertThat(order.getHandoverRescheduleReason()).isEqualTo("Bận lịch cá nhân");
        verify(orderStatusHistoryRepository).save(argThat(history ->
                "HANDOVER_RESCHEDULE_REQUESTED".equals(history.getStatus())));
    }

    @Test
    @DisplayName("requestHandoverReschedule_nonSalesConfirmedOrder_throwsInvalidTransition")
    void requestHandoverReschedule_nonSalesConfirmedOrder_throwsInvalidTransition() {
        Order order = pendingDepositOrder();
        order.setStatus(OrderStatus.DEPOSIT_PAID);
        HandoverRescheduleRequest request = new HandoverRescheduleRequest();
        request.setRequestedHandoverDate(LocalDateTime.now().plusDays(5));
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.requestHandoverReschedule("CUS-1", "ORD-1", request))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.ORDER_INVALID_STATUS_TRANSITION);

        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("reviewHandoverReschedule_approved_updatesHandoverDate")
    void reviewHandoverReschedule_approved_updatesHandoverDate() {
        Order order = salesConfirmedOrderWithHandoverDate();
        LocalDateTime requestedDate = LocalDateTime.now().plusDays(6);
        order.setRequestedHandoverDate(requestedDate);
        order.setHandoverRescheduleStatus(HandoverRescheduleStatus.PENDING);
        InternalHandoverRescheduleDecisionRequest request = new InternalHandoverRescheduleDecisionRequest();
        request.setApproved(true);
        request.setNote("Đã xác nhận với showroom");
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmployeeCode("EMP-1")).thenReturn(Optional.of(employee()));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(OrderDto.builder()
                .orderCode("ORD-1")
                .handoverDate(requestedDate)
                .handoverRescheduleStatus(HandoverRescheduleStatus.APPROVED)
                .build());

        OrderDto result = orderService.reviewHandoverReschedule("ORD-1", request, "EMP-1", false);

        assertThat(result.getHandoverDate()).isEqualTo(requestedDate);
        assertThat(order.getHandoverDate()).isEqualTo(requestedDate);
        assertThat(order.getHandoverRescheduleStatus()).isEqualTo(HandoverRescheduleStatus.APPROVED);
        assertThat(order.getHandoverRescheduleReviewedBy()).isEqualTo("EMP-1");
    }
}
