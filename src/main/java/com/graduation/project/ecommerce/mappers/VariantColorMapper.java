package com.graduation.project.ecommerce.mappers;

import com.graduation.project.ecommerce.dtos.VariantColorDto;
import com.graduation.project.ecommerce.entities.VariantColor;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface VariantColorMapper extends BaseMapper<VariantColor, VariantColorDto> {
}
