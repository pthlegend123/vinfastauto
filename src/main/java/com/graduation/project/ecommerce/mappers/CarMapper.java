package com.graduation.project.ecommerce.mappers;

import com.graduation.project.ecommerce.dtos.CarDto;
import com.graduation.project.ecommerce.entities.Car;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CarMapper extends BaseMapper<Car, CarDto> {
}
