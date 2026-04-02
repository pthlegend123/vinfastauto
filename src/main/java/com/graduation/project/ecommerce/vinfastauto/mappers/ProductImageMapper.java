package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductImageDto;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductImage;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface ProductImageMapper extends BaseMapper<ProductImage, ProductImageDto> {
}
