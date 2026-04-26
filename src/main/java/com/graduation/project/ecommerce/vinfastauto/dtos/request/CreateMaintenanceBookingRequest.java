package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceServiceType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateMaintenanceBookingRequest {
    private MaintenanceServiceType serviceType;
    private String showroom;
    private LocalDateTime scheduledDate;
    private String licensePlate;
    private String vin;
    private Integer mileage;
    private String notes;
}
