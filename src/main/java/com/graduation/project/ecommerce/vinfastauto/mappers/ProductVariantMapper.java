package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import org.mapstruct.Mapper;


/**
 * ProductVariant ↔ ProductVariantDto
 * Dùng ProductSkuMapper để map nested List<ProductSku>
 */
@Mapper(componentModel = "spring", uses = {ProductSkuMapper.class})
public interface ProductVariantMapper extends BaseMapper<ProductVariant, ProductVariantDto> {
}
