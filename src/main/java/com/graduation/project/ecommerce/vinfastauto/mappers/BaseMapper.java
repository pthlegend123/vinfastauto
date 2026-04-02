package com.graduation.project.ecommerce.vinfastauto.mappers;

import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * Base mapper generic — tất cả mapper cụ thể phải extend interface này.
 *
 * @param <E> Entity type
 * @param <D> DTO type
 *
 * MapStruct sẽ tự generate implementation cho tất cả method khi
 * mapper con khai báo @Mapper và implement interface này.
 */
public interface BaseMapper<E, D> {

    D toDto(E entity);

    E toEntity(D dto);

    List<D> toDtoList(List<E> entities);

    void updateEntityFromDto(D dto, @MappingTarget E entity);
}
