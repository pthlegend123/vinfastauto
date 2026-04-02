package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.VariantColorDto;
import com.graduation.project.ecommerce.vinfastauto.entities.VariantColor;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface VariantColorMapper extends BaseMapper<VariantColor, VariantColorDto> {
}
