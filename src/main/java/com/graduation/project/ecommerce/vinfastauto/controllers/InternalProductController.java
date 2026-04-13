package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ProductVariantRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/internal/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class InternalProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@RequestBody CreateProductRequest request) {
        ProductDto dto = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo sản phẩm thành công", dto));
    }

    @PutMapping("/{productCode}")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable String productCode,
            @RequestBody UpdateProductRequest request) {
        ProductDto dto = productService.updateProduct(productCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật sản phẩm thành công", dto));
    }

    @DeleteMapping("/{productCode}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String productCode) {
        productService.deleteProduct(productCode);
        return ResponseEntity.ok(ApiResponse.success("Xóa sản phẩm thành công", null));
    }

    @PostMapping("/{productCode}/variants")
    public ResponseEntity<ApiResponse<ProductVariantDto>> addVariant(
            @PathVariable String productCode,
            @RequestBody ProductVariantRequest request) {
        ProductVariantDto dto = productService.addVariant(productCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm phiên bản sản phẩm thành công", dto));
    }

    @PutMapping("/{productCode}/variants/{variantCode}")
    public ResponseEntity<ApiResponse<ProductVariantDto>> updateVariant(
            @PathVariable String productCode,
            @PathVariable String variantCode,
            @RequestBody ProductVariantRequest request) {
        ProductVariantDto dto = productService.updateVariant(productCode, variantCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật phiên bản sản phẩm thành công", dto));
    }

    @DeleteMapping("/{productCode}/variants/{variantCode}")
    public ResponseEntity<ApiResponse<Void>> deleteVariant(
            @PathVariable String productCode,
            @PathVariable String variantCode) {
        productService.deleteVariant(productCode, variantCode);
        return ResponseEntity.ok(ApiResponse.success("Xóa phiên bản sản phẩm thành công", null));
    }

    @PostMapping("/variants/{variantCode}/images")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @PathVariable String variantCode,
            @RequestParam String sku,
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "false") boolean isThumbnail) {
        String imageUrl = productService.uploadVariantImage(variantCode, sku, file, isThumbnail);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Upload ảnh thành công", imageUrl));
    }

    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(@PathVariable Integer imageId) {
        productService.deleteProductImage(imageId);
        return ResponseEntity.ok(ApiResponse.success("Xóa ảnh thành công", null));
    }
}
