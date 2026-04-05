package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductSkuDto;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {MasterColorMapper.class, ProductImageMapper.class})
public interface ProductSkuMapper extends BaseMapper<ProductSku, ProductSkuDto> {
}
