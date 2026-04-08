package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * TestDrive ↔ TestDriveDto
 */
@Mapper(componentModel = "spring")
public interface TestDriveMapper extends BaseMapper<TestDrive, TestDriveDto> {

    // ──────────────── Entity → DTO ────────────────

    @Override
    @Mapping(source = "customer.customerCode", target = "customerCode")
    @Mapping(source = "customer.fullName", target = "customerName")
    @Mapping(source = "product.productCode", target = "productCode")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "assignedEmployee.employeeCode", target = "assignedEmployeeCode")
    @Mapping(source = "assignedEmployee.fullName", target = "assignedEmployeeName")

    TestDriveDto toDto(TestDrive testDrive);

    // ──────────────── DTO → Entity ────────────────

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    TestDrive toEntity(TestDriveDto testDriveDto);

    // ──────────────── Update Entity từ DTO ────────────────

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    void updateEntityFromDto(TestDriveDto testDriveDto, @MappingTarget TestDrive testDrive);
}
