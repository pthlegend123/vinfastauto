package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.NotificationDto;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;

import java.util.List;

public interface NotificationService {

    List<NotificationDto> getNotifications(String customerCode);

    long getUnreadCount(String customerCode);

    NotificationDto markAsRead(String customerCode, Integer notificationId);

    void markAllAsRead(String customerCode);

    void createNotification(String customerCode, NotificationType type, String title, String message, String referenceCode);
}
