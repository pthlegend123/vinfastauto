package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request tạo sản phẩm mới (MANAGER only).
 */
@Data
public class CreateProductRequest {

    private String name;
    private ProductType type;
    private String description;

    /** Thông số xe ô tô — bắt buộc nếu type = CAR */
    private CarSpecRequest carSpec;

    /** Thông số xe máy — bắt buộc nếu type = MOTORCYCLE */
    private MotorcycleSpecRequest motorcycleSpec;

    /** Các phiên bản sản phẩm (tùy chọn khi tạo) */
    private List<VariantRequest> variants;

    @Data
    public static class CarSpecRequest {
        private Integer seatingCapacity;
        private String drivetrain;
        private String adasLevel;
        private Integer airbags;
    }

    @Data
    public static class MotorcycleSpecRequest {
        private Integer motorPower;
        private String waterproofStandard;
        private Integer trunkVolume;
    }

    @Data
    public static class VariantRequest {
        private String variantName;
        private String batteryCapacity;
        private Integer rangePerCharge;
        private BigDecimal price;
        private BigDecimal batterySubscriptionPrice;
    }
}
