package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MasterColorDto;
import com.graduation.project.ecommerce.vinfastauto.entities.MasterColor;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MasterColorMapper extends BaseMapper<MasterColor, MasterColorDto> {
}
