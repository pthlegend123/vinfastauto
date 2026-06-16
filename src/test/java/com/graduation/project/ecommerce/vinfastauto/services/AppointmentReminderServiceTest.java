package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import com.graduation.project.ecommerce.vinfastauto.repositories.NotificationRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.TestDriveRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentReminderServiceTest {

    @Mock private TestDriveRepository testDriveRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks private AppointmentReminderService reminderService;

    @Test
    void sendDailyReminders_upcomingAppointments_createsTestDriveAndHandoverNotifications() {
        LocalDateTime inSevenDays = LocalDate.now().plusDays(7).atTime(9, 30);
        Customer customer = customer();
        Product product = Product.builder().productCode("PROD-1").name("VF 8").build();
        ProductSku sku = sku(product);

        TestDrive testDrive = TestDrive.builder()
                .testDriveCode("TDR-1")
                .customer(customer)
                .product(product)
                .scheduledDate(inSevenDays)
                .location("VinFast Hai Ba Trung")
                .status(TestDriveStatus.CONFIRMED)
                .build();
        Order order = Order.builder()
                .orderCode("ORD-1")
                .customer(customer)
                .productSku(sku)
                .handoverDate(inSevenDays)
                .depositAmount(BigDecimal.ZERO)
                .totalPrice(BigDecimal.valueOf(1_000_000_000L))
                .status(OrderStatus.SALES_CONFIRMED)
                .build();

        when(testDriveRepository.findByStatusInAndScheduledDateBetween(any(), any(), any()))
                .thenReturn(List.of(testDrive));
        when(orderRepository.findByStatusInAndTestDriveDateBetween(any(), any(), any()))
                .thenReturn(List.of());
        when(orderRepository.findByStatusAndHandoverDateBetween(eq(OrderStatus.SALES_CONFIRMED), any(), any()))
                .thenReturn(List.of(order));
        when(notificationRepository.existsByCustomer_CustomerCodeAndNotificationTypeAndReferenceCodeAndTitleAndCreatedAtBetween(
                any(), any(), any(), any(), any(), any()))
                .thenReturn(false);

        reminderService.sendDailyReminders();

        verify(notificationService).createNotification(
                eq("CUS-1"),
                eq(NotificationType.TEST_DRIVE),
                eq("Nhắc lịch lái thử trước 1 tuần"),
                any(),
                eq("TDR-1")
        );
        verify(notificationService).createNotification(
                eq("CUS-1"),
                eq(NotificationType.ORDER),
                eq("Nhắc lịch nhận xe trước 1 tuần"),
                any(),
                eq("ORD-1")
        );
    }

    @Test
    void sendDailyReminders_existingReminderToday_doesNotCreateDuplicate() {
        LocalDateTime today = LocalDate.now().atTime(10, 0);
        TestDrive testDrive = TestDrive.builder()
                .testDriveCode("TDR-1")
                .customer(customer())
                .product(Product.builder().productCode("PROD-1").name("VF 8").build())
                .scheduledDate(today)
                .status(TestDriveStatus.CONFIRMED)
                .build();

        when(testDriveRepository.findByStatusInAndScheduledDateBetween(any(), any(), any()))
                .thenReturn(List.of(testDrive));
        when(orderRepository.findByStatusInAndTestDriveDateBetween(any(), any(), any()))
                .thenReturn(List.of());
        when(orderRepository.findByStatusAndHandoverDateBetween(eq(OrderStatus.SALES_CONFIRMED), any(), any()))
                .thenReturn(List.of());
        when(notificationRepository.existsByCustomer_CustomerCodeAndNotificationTypeAndReferenceCodeAndTitleAndCreatedAtBetween(
                any(), any(), any(), any(), any(), any()))
                .thenReturn(true);

        reminderService.sendDailyReminders();

        verify(notificationService, never()).createNotification(any(), any(), any(), any(), any());
    }

    private Customer customer() {
        return Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyen Van A")
                .phone("0900000000")
                .telegramChatId("123456789")
                .build();
    }

    private ProductSku sku(Product product) {
        ProductVariant variant = ProductVariant.builder()
                .variantCode("VAR-1")
                .productCode(product.getProductCode())
                .variantName("Plus")
                .product(product)
                .build();
        return ProductSku.builder()
                .sku("SKU-1")
                .variantCode("VAR-1")
                .colorCode("WHITE")
                .variant(variant)
                .build();
    }
}
