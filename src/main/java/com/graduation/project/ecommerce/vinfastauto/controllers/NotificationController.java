package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.NotificationDto;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationDto>>> getNotifications() {
        String customerCode = getCode();
        List<NotificationDto> notifications = notificationService.getNotifications(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông báo thành công", notifications));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        String customerCode = getCode();
        long count = notificationService.getUnreadCount(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thông báo chưa đọc thành công", Map.of("count", count)));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationDto>> markAsRead(@PathVariable Integer notificationId) {
        String customerCode = getCode();
        NotificationDto dto = notificationService.markAsRead(customerCode, notificationId);
        return ResponseEntity.ok(ApiResponse.success("Đánh dấu đã đọc thành công", dto));
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        String customerCode = getCode();
        notificationService.markAllAsRead(customerCode);
        return ResponseEntity.ok(ApiResponse.success("Đánh dấu tất cả đã đọc thành công", null));
    }

    private String getCode() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
