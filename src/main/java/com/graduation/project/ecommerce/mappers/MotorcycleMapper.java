package com.graduation.project.ecommerce.mappers;

import com.graduation.project.ecommerce.dtos.MotorcycleDto;
import com.graduation.project.ecommerce.entities.Motorcycle;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface MotorcycleMapper extends BaseMapper<Motorcycle, MotorcycleDto> {
}
