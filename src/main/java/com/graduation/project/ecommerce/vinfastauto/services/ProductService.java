package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.MasterColorDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductSkuDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AddColorRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ProductVariantRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {

    PagedResponse<ProductDto> getAllProducts(int page, int size, String sortBy, String sortDir);

    PagedResponse<ProductDto> getAllProductsInternal(int page, int size, String search, String stockAlert);

    ProductDto getProductByCode(String productCode);

    ProductDto createProduct(CreateProductRequest request);

    ProductDto updateProduct(String productCode, UpdateProductRequest request);

    void deleteProduct(String productCode);

    ProductVariantDto addVariant(String productCode, ProductVariantRequest request);

    ProductVariantDto updateVariant(String productCode, String variantCode, ProductVariantRequest request);

    void deleteVariant(String productCode, String variantCode);

    String uploadVariantImage(String variantCode, String sku, MultipartFile file, boolean isThumbnail);

    void deleteProductImage(Integer imageId);

    List<MasterColorDto> getAllMasterColors();

    ProductSkuDto addColorToVariant(String productCode, String variantCode, AddColorRequest request);

    void removeColorFromVariant(String productCode, String variantCode, String colorCode);

    ProductSkuDto updateSkuStock(String sku, Integer stockQuantity);
}
