package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.InvoiceDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface InvoiceMapper extends BaseMapper<Invoice, InvoiceDto> {

    @Override
    @Mapping(target = "orderCode", source = "order.orderCode")
    @Mapping(target = "orderStatus", source = "order.status")
    @Mapping(target = "creatorEmployeeCode", source = "creatorEmployee.employeeCode")
    @Mapping(target = "creatorEmployeeName", source = "creatorEmployee.fullName")
    InvoiceDto toDto(Invoice entity);

    @Override
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "creatorEmployee", ignore = true)
    Invoice toEntity(InvoiceDto dto);

    @Override
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "creatorEmployee", ignore = true)
    void updateEntityFromDto(InvoiceDto dto, @MappingTarget Invoice entity);
}
