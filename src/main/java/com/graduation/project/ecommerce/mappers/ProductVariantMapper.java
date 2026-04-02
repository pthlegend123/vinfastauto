package com.graduation.project.ecommerce.mappers;

import com.graduation.project.ecommerce.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.entities.ProductVariant;
import org.mapstruct.Mapper;


/**
 * ProductVariant ↔ ProductVariantDto
 * Dùng VariantColorMapper để map nested List<VariantColor> → List<VariantColorDto>
 */
@Mapper(componentModel = "spring", uses = {VariantColorMapper.class})
public interface ProductVariantMapper extends BaseMapper<ProductVariant, ProductVariantDto> {
}
