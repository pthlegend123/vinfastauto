package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.VnpayInvoiceRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.enums.VnpayResponse;
import com.graduation.project.ecommerce.vinfastauto.mappers.InvoiceMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.InvoiceRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderStatusHistoryRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.InvoiceServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock private InvoiceRepository invoiceRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private OrderStatusHistoryRepository orderStatusHistoryRepository;
    @Mock private InvoiceMapper invoiceMapper;
    @Mock private VnpayService vnpayService;
    @Mock private NotificationService notificationService;
    @Mock private InventoryService inventoryService;
    @Mock private InvoicePdfService invoicePdfService;

    @InjectMocks private InvoiceServiceImpl invoiceService;

    private Order order(OrderStatus status) {
        Customer customer = Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyen Van A")
                .phone("0900000000")
                .build();
        ProductSku sku = ProductSku.builder().sku("SKU-1").build();
        return Order.builder()
                .orderCode("ORD-1")
                .customer(customer)
                .productSku(sku)
                .depositAmount(BigDecimal.valueOf(50_000_000L))
                .totalPrice(BigDecimal.valueOf(1_000_000_000L))
                .status(status)
                .build();
    }

    @Test
    @DisplayName("generateVnpayInvoice_pendingInternalInvoiceButOrderCancelled_rejectsCallback")
    void generateVnpayInvoice_pendingInternalInvoiceButOrderCancelled_rejectsCallback() {
        Order cancelledOrder = order(OrderStatus.CANCELLED);
        Invoice pendingInvoice = Invoice.builder()
                .invoiceCode("INV-1")
                .order(cancelledOrder)
                .invoiceType(InvoiceType.DIRECT_PURCHASE)
                .amount(cancelledOrder.getTotalPrice())
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .status(InvoiceStatus.PENDING)
                .build();
        when(invoiceRepository.findByInvoiceCode("INV-1")).thenReturn(Optional.of(pendingInvoice));

        VnpayResponse response = invoiceService.generateVnpayInvoice(VnpayInvoiceRequest.builder()
                .vnp_TxnRef("INV-1")
                .vnp_Amount("100000000000")
                .vnp_ResponseCode("00")
                .vnp_TransactionNo("VNP-1")
                .build());

        assertThat(response).isEqualTo(VnpayResponse.ORDER_INVALID_STATUS);
        assertThat(pendingInvoice.getStatus()).isEqualTo(InvoiceStatus.PENDING);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    @DisplayName("generateVnpayInvoice_customerDepositSuccess_reservesStockAndCreatesDepositInvoice")
    void generateVnpayInvoice_customerDepositSuccess_reservesStockAndCreatesDepositInvoice() {
        Order pendingOrder = order(OrderStatus.PENDING_DEPOSIT);
        when(invoiceRepository.findByInvoiceCode("ORD-1")).thenReturn(Optional.empty());
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(pendingOrder));
        when(invoiceRepository.existsByInvoiceCode(anyString())).thenReturn(false);

        VnpayResponse response = invoiceService.generateVnpayInvoice(VnpayInvoiceRequest.builder()
                .vnp_TxnRef("ORD-1")
                .vnp_Amount("5000000000")
                .vnp_ResponseCode("00")
                .vnp_TransactionNo("VNP-1")
                .vnp_OrderInfo("Thanh toán đơn hàng ORD-1")
                .vnp_PayDate("20260529143000")
                .build());

        assertThat(response).isEqualTo(VnpayResponse.SUCCESS);
        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatus.DEPOSIT_PAID);
        verify(inventoryService).reserveOne("SKU-1");
        verify(orderRepository).save(pendingOrder);
        verify(invoiceRepository).save(any(Invoice.class));
    }

    @Test
    @DisplayName("generateVnpayInvoice_customerRetryTxnRef_mapsToOriginalOrderCode")
    void generateVnpayInvoice_customerRetryTxnRef_mapsToOriginalOrderCode() {
        Order pendingOrder = order(OrderStatus.PENDING_DEPOSIT);
        String retryTxnRef = "ORD-1-RABC123";
        when(invoiceRepository.findByInvoiceCode(retryTxnRef)).thenReturn(Optional.empty());
        when(orderRepository.findByOrderCode("ORD-1")).thenReturn(Optional.of(pendingOrder));
        when(invoiceRepository.existsByInvoiceCode(anyString())).thenReturn(false);

        VnpayResponse response = invoiceService.generateVnpayInvoice(VnpayInvoiceRequest.builder()
                .vnp_TxnRef(retryTxnRef)
                .vnp_Amount("5000000000")
                .vnp_ResponseCode("00")
                .vnp_TransactionNo("VNP-RETRY-1")
                .vnp_OrderInfo("Thanh toán đơn hàng retry")
                .vnp_PayDate("20260530113000")
                .build());

        assertThat(response).isEqualTo(VnpayResponse.SUCCESS);
        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatus.DEPOSIT_PAID);
        verify(orderRepository).findByOrderCode("ORD-1");
        verify(inventoryService).reserveOne("SKU-1");
        verify(invoiceRepository).save(any(Invoice.class));
    }
}
