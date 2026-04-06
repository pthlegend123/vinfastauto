package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Notification;
import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByCustomer_CustomerCodeOrderByCreatedAtDesc(String customerCode);

    List<Notification> findByCustomer_CustomerCodeAndIsReaded(String customerCode, Boolean isReaded);

    List<Notification> findByCustomer_CustomerCodeAndNotificationType(String customerCode, NotificationType type);

    long countByCustomer_CustomerCodeAndIsReaded(String customerCode, Boolean isReaded);
}
