package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Request cập nhật thông tin sản phẩm (MANAGER only).
 * Tất cả các trường đều tùy chọn — chỉ trường nào có giá trị thì mới được cập nhật.
 */
@Data
public class UpdateProductRequest {

    private String name;
    private String description;

    /** Cập nhật thông số xe ô tô */
    private CarSpecUpdate carSpec;

    /** Cập nhật thông số xe máy */
    private MotorcycleSpecUpdate motorcycleSpec;

    @Data
    public static class CarSpecUpdate {
        private Integer seatingCapacity;
        private String drivetrain;
        private String adasLevel;
        private Integer airbags;
    }

    @Data
    public static class MotorcycleSpecUpdate {
        private Integer motorPower;
        private String waterproofStandard;
        private Integer trunkVolume;
    }
}
