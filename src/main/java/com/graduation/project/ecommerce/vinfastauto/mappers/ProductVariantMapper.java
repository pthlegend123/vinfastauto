package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


/**
 * ProductVariant ↔ ProductVariantDto
 * Dùng ProductSkuMapper để map nested List<ProductSku>
 */
@Mapper(componentModel = "spring", uses = {ProductSkuMapper.class})
public interface ProductVariantMapper extends BaseMapper<ProductVariant, ProductVariantDto> {

    @Override
    @Mapping(target = "batterySubscriptionPrice", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductVariant toEntity(ProductVariantDto dto);

    @Override
    @Mapping(target = "batterySubscriptionPrice", ignore = true)
    @Mapping(target = "product", ignore = true)
    void updateEntityFromDto(ProductVariantDto dto, @MappingTarget ProductVariant entity);
}
