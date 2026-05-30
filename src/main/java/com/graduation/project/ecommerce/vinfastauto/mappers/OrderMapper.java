package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {OrderStatusHistoryMapper.class})
public interface OrderMapper extends BaseMapper<Order, OrderDto> {

    @Override
    @Mapping(target = "customerCode", source = "customer.customerCode")
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "sku", source = "productSku.sku")
    @Mapping(target = "productName", source = "productSku.variant.product.name")
    @Mapping(target = "variantName", source = "productSku.variant.variantName")
    @Mapping(target = "colorName", source = "productSku.color.colorName")
    @Mapping(target = "colorHex", source = "productSku.color.colorHex")
    @Mapping(target = "assignedEmployeeCode", source = "assignedEmployee.employeeCode")
    @Mapping(target = "assignedEmployeeName", source = "assignedEmployee.fullName")
    @Mapping(target = "statusHistory", source = "statusHistory")
    OrderDto toDto(Order entity);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "productSku", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "statusHistory", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    Order toEntity(OrderDto dto);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "productSku", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "statusHistory", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    void updateEntityFromDto(OrderDto dto, @MappingTarget Order entity);
}
