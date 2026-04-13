package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderStatusHistoryDto;
import com.graduation.project.ecommerce.vinfastauto.entities.OrderStatusHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrderStatusHistoryMapper extends BaseMapper<OrderStatusHistory, OrderStatusHistoryDto> {

    @Override
    @Mapping(target = "orderCode", source = "order.orderCode")
    OrderStatusHistoryDto toDto(OrderStatusHistory entity);

    @Override
    @Mapping(target = "order", ignore = true)
    OrderStatusHistory toEntity(OrderStatusHistoryDto dto);

    @Override
    @Mapping(target = "order", ignore = true)
    void updateEntityFromDto(OrderStatusHistoryDto dto, @MappingTarget OrderStatusHistory entity);
}
