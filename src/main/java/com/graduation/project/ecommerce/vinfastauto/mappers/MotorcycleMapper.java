package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MotorcycleDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Motorcycle;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface MotorcycleMapper extends BaseMapper<Motorcycle, MotorcycleDto> {
}
