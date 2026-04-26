package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceServiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceBookingDto {

    private String bookingCode;
    private String customerCode;
    private String customerName;
    private String technicianCode;
    private String technicianName;
    private MaintenanceServiceType serviceType;
    private String showroom;
    private LocalDateTime scheduledDate;
    private String licensePlate;
    private String vin;
    private Integer mileage;
    private String notes;
    private String cancellationReason;
    private MaintenanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
