package com.graduation.project.ecommerce.vinfastauto.entities;

import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.HandoverRescheduleStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Bảng orders — đơn hàng & đặt cọc xe VinFast
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "order_code", unique = true, nullable = false, length = 50)
    private String orderCode;

    @Column(name = "deposit_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal depositAmount;

    @Column(name = "total_price", nullable = false, precision = 15, scale = 0)
    private BigDecimal totalPrice;

    /** Lịch hẹn lái thử kèm theo đơn (nếu có) */
    @Column(name = "test_drive_date")
    private LocalDateTime testDriveDate;

    /** Lịch hẹn bàn giao xe */
    @Column(name = "handover_date")
    private LocalDateTime handoverDate;

    @Column(name = "handover_location", length = 255)
    private String handoverLocation;

    @Column(name = "requested_handover_date")
    private LocalDateTime requestedHandoverDate;

    @Column(name = "handover_reschedule_reason", length = 500)
    private String handoverRescheduleReason;

    @Column(name = "handover_reschedule_note", length = 500)
    private String handoverRescheduleNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "handover_reschedule_status")
    private HandoverRescheduleStatus handoverRescheduleStatus;

    @Column(name = "handover_reschedule_reviewed_at")
    private LocalDateTime handoverRescheduleReviewedAt;

    @Column(name = "handover_reschedule_reviewed_by", length = 50)
    private String handoverRescheduleReviewedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING_DEPOSIT;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_code", referencedColumnName = "customer_code", nullable = false)
    private Customer customer;

    /** Nullable — sale được giao phụ trách */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_code", referencedColumnName = "employee_code")
    private Employee assignedEmployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sku", referencedColumnName = "sku", nullable = false)
    private ProductSku productSku;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @BatchSize(size = 20)
    @Builder.Default
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Invoice> invoices = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
