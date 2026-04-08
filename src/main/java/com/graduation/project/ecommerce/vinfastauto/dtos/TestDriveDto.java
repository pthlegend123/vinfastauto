package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestDriveDto {

    private Integer id;
    private String testDriveCode;
    private String customerCode;
    private String customerName;
    private String productCode;
    private String productName;
    private String variantCode;
    private String assignedEmployeeCode;
    private String assignedEmployeeName;
    private LocalDateTime scheduledDate;
    private String location;
    private Integer expectedDurationMinutes;
    private String note;
    private String cancellationReason;
    private TestDriveStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
