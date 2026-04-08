package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Request để cập nhật trạng thái lịch lái thử (dành cho nhân viên)
 */
@Data
public class TestDriveStatusUpdateRequest {

    /** Trạng thái mới: PENDING, CONFIRMED, COMPLETED, CANCELLED */
    private String newStatus;

    /** Mã nhân viên được giao phụ trách (tùy chọn) */
    private String assignedEmployeeCode;

    /** Lý do hủy (nếu trạng thái = CANCELLED) */
    private String cancellationReason;
}
