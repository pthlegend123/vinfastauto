package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper extends BaseMapper<Employee, EmployeeDto> {

    @Override
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "testDrives", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    Employee toEntity(EmployeeDto dto);

    @Override
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "testDrives", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    void updateEntityFromDto(EmployeeDto dto, @MappingTarget Employee entity);
}
