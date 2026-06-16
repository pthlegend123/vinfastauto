package com.graduation.project.ecommerce.vinfastauto.services;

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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentReminderService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TestDriveRepository testDriveRepository;
    private final OrderRepository orderRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "${app.reminders.cron:0 0 8 * * *}", zone = "Asia/Ho_Chi_Minh")
    @Transactional(readOnly = true)
    public void sendDailyReminders() {
        LocalDate today = LocalDate.now();
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = today.plusDays(7).atTime(23, 59, 59);

        sendTestDriveReminders(today, from, to);
        sendOrderTestDriveReminders(today, from, to);
        sendHandoverReminders(today, from, to);
    }

    private void sendTestDriveReminders(LocalDate today, LocalDateTime from, LocalDateTime to) {
        List<TestDrive> testDrives = testDriveRepository.findByStatusInAndScheduledDateBetween(
                List.of(TestDriveStatus.PENDING, TestDriveStatus.CONFIRMED),
                from,
                to
        );

        for (TestDrive testDrive : testDrives) {
            String title = buildTitle("lái thử", testDrive.getScheduledDate(), today);
            String message = "Bạn có lịch lái thử " + testDrive.getTestDriveCode()
                    + " vào " + formatDateTime(testDrive.getScheduledDate())
                    + ". Xe: " + safeProductName(testDrive.getProduct()) + "."
                    + optionalLocation(testDrive.getLocation());
            createReminderIfAbsentToday(
                    testDrive.getCustomer().getCustomerCode(),
                    NotificationType.TEST_DRIVE,
                    title,
                    message,
                    testDrive.getTestDriveCode(),
                    today
            );
        }
    }

    private void sendOrderTestDriveReminders(LocalDate today, LocalDateTime from, LocalDateTime to) {
        List<Order> orders = orderRepository.findByStatusInAndTestDriveDateBetween(
                List.of(OrderStatus.PENDING_DEPOSIT, OrderStatus.DEPOSIT_PAID, OrderStatus.SALES_CONFIRMED),
                from,
                to
        );

        for (Order order : orders) {
            String title = buildTitle("lái thử", order.getTestDriveDate(), today);
            String message = "Đơn hàng " + order.getOrderCode()
                    + " có lịch lái thử vào " + formatDateTime(order.getTestDriveDate())
                    + ". Xe: " + safeProductName(order.getProductSku()) + ".";
            createReminderIfAbsentToday(
                    order.getCustomer().getCustomerCode(),
                    NotificationType.TEST_DRIVE,
                    title,
                    message,
                    order.getOrderCode(),
                    today
            );
        }
    }

    private void sendHandoverReminders(LocalDate today, LocalDateTime from, LocalDateTime to) {
        List<Order> orders = orderRepository.findByStatusAndHandoverDateBetween(OrderStatus.SALES_CONFIRMED, from, to);

        for (Order order : orders) {
            String title = buildTitle("nhận xe", order.getHandoverDate(), today);
            String message = "Đơn hàng " + order.getOrderCode()
                    + " có lịch nhận xe vào " + formatDateTime(order.getHandoverDate())
                    + ". Xe: " + safeProductName(order.getProductSku()) + ".";
            message += optionalLocation(order.getHandoverLocation());
            createReminderIfAbsentToday(
                    order.getCustomer().getCustomerCode(),
                    NotificationType.ORDER,
                    title,
                    message,
                    order.getOrderCode(),
                    today
            );
        }
    }

    private void createReminderIfAbsentToday(
            String customerCode,
            NotificationType type,
            String title,
            String message,
            String referenceCode,
            LocalDate today
    ) {
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = today.atTime(23, 59, 59);
        boolean exists = notificationRepository
                .existsByCustomer_CustomerCodeAndNotificationTypeAndReferenceCodeAndTitleAndCreatedAtBetween(
                        customerCode,
                        type,
                        referenceCode,
                        title,
                        from,
                        to
                );
        if (exists) {
            return;
        }

        notificationService.createNotification(customerCode, type, title, message, referenceCode);
    }

    private String buildTitle(String eventName, LocalDateTime scheduledDate, LocalDate today) {
        long daysUntil = ChronoUnit.DAYS.between(today, scheduledDate.toLocalDate());
        if (daysUntil == 0) {
            return "Nhắc lịch " + eventName + " hôm nay";
        }
        if (daysUntil == 7) {
            return "Nhắc lịch " + eventName + " trước 1 tuần";
        }
        return "Nhắc lịch " + eventName + " còn " + daysUntil + " ngày";
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DATE_TIME_FORMATTER);
    }

    private String optionalLocation(String location) {
        if (!StringUtils.hasText(location)) {
            return "";
        }
        return " Địa điểm: " + location.trim() + ".";
    }

    private String safeProductName(Product product) {
        if (product == null || !StringUtils.hasText(product.getName())) {
            return "chưa xác định";
        }
        return product.getName();
    }

    private String safeProductName(ProductSku productSku) {
        if (productSku == null) {
            return "chưa xác định";
        }
        ProductVariant variant = productSku.getVariant();
        if (variant == null || variant.getProduct() == null || !StringUtils.hasText(variant.getProduct().getName())) {
            return productSku.getSku();
        }
        return variant.getProduct().getName();
    }
}
