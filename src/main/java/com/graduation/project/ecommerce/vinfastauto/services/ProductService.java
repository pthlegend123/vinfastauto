package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ProductVariantRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ProductService {

    PagedResponse<ProductDto> getAllProducts(int page, int size, String sortBy, String sortDir);

    ProductDto getProductByCode(String productCode);

    ProductDto createProduct(CreateProductRequest request);

    ProductDto updateProduct(String productCode, UpdateProductRequest request);

    void deleteProduct(String productCode);

    ProductVariantDto addVariant(String productCode, ProductVariantRequest request);

    ProductVariantDto updateVariant(String productCode, String variantCode, ProductVariantRequest request);

    void deleteVariant(String productCode, String variantCode);

    String uploadVariantImage(String variantCode, String sku, MultipartFile file, boolean isThumbnail);

    void deleteProductImage(Integer imageId);
}
