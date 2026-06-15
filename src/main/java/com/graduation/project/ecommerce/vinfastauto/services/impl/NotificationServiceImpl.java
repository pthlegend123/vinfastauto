package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.NotificationDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Notification;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.NotificationRepository;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import com.graduation.project.ecommerce.vinfastauto.services.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final CustomerRepository customerRepository;
    private final TelegramService telegramService;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getNotifications(String customerCode) {
        return notificationRepository
                .findByCustomer_CustomerCodeOrderByCreatedAtDesc(customerCode)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String customerCode) {
        return notificationRepository.countByCustomer_CustomerCodeAndIsReaded(customerCode, false);
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(String customerCode, Integer notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        if (!notification.getCustomer().getCustomerCode().equals(customerCode)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        notification.setIsReaded(true);
        return toDto(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void markAllAsRead(String customerCode) {
        List<Notification> unread = notificationRepository
                .findByCustomer_CustomerCodeAndIsReaded(customerCode, false);
        unread.forEach(n -> n.setIsReaded(true));
        notificationRepository.saveAll(unread);
    }

    @Override
    @Transactional
    @Async
    public void createNotification(String customerCode, NotificationType type,
                                   String title, String message, String referenceCode) {
        Customer customer = customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));

        Notification notification = Notification.builder()
                .customer(customer)
                .notificationType(type)
                .title(title)
                .message(message)
                .referenceCode(referenceCode)
                .isReaded(false)
                .build();

        notificationRepository.save(notification);
        telegramService.sendCustomerNotification(customer, title, message);
        log.info("Created {} notification for customer {}: {}", type, customerCode, title);
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .customerCode(n.getCustomer().getCustomerCode())
                .notificationType(n.getNotificationType())
                .title(n.getTitle())
                .message(n.getMessage())
                .referenceCode(n.getReferenceCode())
                .isReaded(n.getIsReaded())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
