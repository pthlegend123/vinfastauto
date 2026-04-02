package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Product ↔ ProductDto
 *
 * Chú ý:
 *  - Entity: car        → DTO: carSpec
 *  - Entity: motorcycle → DTO: motorcycleSpec
 *  - Các mapper lồng nhau được inject qua `uses`
 */
@Mapper(
    componentModel = "spring",
    uses = {CarMapper.class, MotorcycleMapper.class, ProductVariantMapper.class, ProductImageMapper.class}
)
public interface ProductMapper extends BaseMapper<Product, ProductDto> {

    // ──────────────── Entity → DTO ────────────────

    @Override
    @Mapping(source = "car",        target = "carSpec")
    @Mapping(source = "motorcycle", target = "motorcycleSpec")
    ProductDto toDto(Product product);

    // ──────────────── DTO → Entity ────────────────

    @Override
    @Mapping(source = "carSpec",        target = "car")
    @Mapping(source = "motorcycleSpec", target = "motorcycle")
    // Bỏ qua các quan hệ bidirectional để tránh vòng lặp khi tạo mới
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "images",   ignore = true)
    Product toEntity(ProductDto productDto);

    // ──────────────── Update Entity từ DTO ────────────────

    @Override
    @Mapping(source = "carSpec",        target = "car")
    @Mapping(source = "motorcycleSpec", target = "motorcycle")
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "images",   ignore = true)
    void updateEntityFromDto(ProductDto productDto, @MappingTarget Product product);
}
