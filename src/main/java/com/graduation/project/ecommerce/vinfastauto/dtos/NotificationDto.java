package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private Integer id;
    private String customerCode;
    private NotificationType notificationType;
    private String title;
    private String message;
    private String referenceCode;
    private Boolean isReaded;
    private LocalDateTime createdAt;
}
