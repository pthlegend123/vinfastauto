package com.graduation.project.ecommerce.mappers;

import com.graduation.project.ecommerce.dtos.ProductImageDto;
import com.graduation.project.ecommerce.entities.ProductImage;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface ProductImageMapper extends BaseMapper<ProductImage, ProductImageDto> {
}
