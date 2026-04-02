package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.CarDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Car;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CarMapper extends BaseMapper<Car, CarDto> {
}
