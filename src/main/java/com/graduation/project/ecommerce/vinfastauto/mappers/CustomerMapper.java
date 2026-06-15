package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper extends BaseMapper<Customer, CustomerDto> {

    @Override
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "testDrives", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "notifications", ignore = true)
    @Mapping(target = "telegramChatId", ignore = true)
    Customer toEntity(CustomerDto dto);

    @Override
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "testDrives", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "notifications", ignore = true)
    @Mapping(target = "telegramChatId", ignore = true)
    void updateEntityFromDto(CustomerDto dto, @MappingTarget Customer entity);
}
