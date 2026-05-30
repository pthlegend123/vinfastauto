package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MasterColorDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductSkuDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AddColorRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ProductVariantRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateStockRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/internal/products")
@RequiredArgsConstructor
public class InternalProductController {

    private final ProductService productService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'SALES')")
    public ResponseEntity<ApiResponse<PagedResponse<ProductDto>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String stockAlert) {
        PagedResponse<ProductDto> products = productService.getAllProductsInternal(page, size, search, stockAlert);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sản phẩm thành công", products));
    }

    @GetMapping("/{productCode}")
    @PreAuthorize("hasAnyRole('MANAGER', 'SALES')")
    public ResponseEntity<ApiResponse<ProductDto>> getProductByCode(@PathVariable String productCode) {
        ProductDto product = productService.getProductByCode(productCode);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết sản phẩm thành công", product));
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@RequestBody CreateProductRequest request) {
        ProductDto dto = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo sản phẩm thành công", dto));
    }

    @PutMapping("/{productCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable String productCode,
            @RequestBody UpdateProductRequest request) {
        ProductDto dto = productService.updateProduct(productCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật sản phẩm thành công", dto));
    }

    @DeleteMapping("/{productCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String productCode) {
        productService.deleteProduct(productCode);
        return ResponseEntity.ok(ApiResponse.success("Xóa sản phẩm thành công", null));
    }

    @PostMapping("/{productCode}/variants")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> addVariant(
            @PathVariable String productCode,
            @RequestBody ProductVariantRequest request) {
        ProductVariantDto dto = productService.addVariant(productCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm phiên bản sản phẩm thành công", dto));
    }

    @PutMapping("/{productCode}/variants/{variantCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> updateVariant(
            @PathVariable String productCode,
            @PathVariable String variantCode,
            @RequestBody ProductVariantRequest request) {
        ProductVariantDto dto = productService.updateVariant(productCode, variantCode, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật phiên bản sản phẩm thành công", dto));
    }

    @DeleteMapping("/{productCode}/variants/{variantCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteVariant(
            @PathVariable String productCode,
            @PathVariable String variantCode) {
        productService.deleteVariant(productCode, variantCode);
        return ResponseEntity.ok(ApiResponse.success("Xóa phiên bản sản phẩm thành công", null));
    }

    @PostMapping("/variants/{variantCode}/images")
    @PreAuthorize("hasRole('MANAGER')")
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
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteImage(@PathVariable Integer imageId) {
        productService.deleteProductImage(imageId);
        return ResponseEntity.ok(ApiResponse.success("Xóa ảnh thành công", null));
    }

    @GetMapping("/master-colors")
    @PreAuthorize("hasAnyRole('MANAGER', 'SALES')")
    public ResponseEntity<ApiResponse<List<MasterColorDto>>> getAllMasterColors() {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách màu sắc thành công", productService.getAllMasterColors()));
    }

    @PostMapping("/{productCode}/variants/{variantCode}/colors")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductSkuDto>> addColor(
            @PathVariable String productCode,
            @PathVariable String variantCode,
            @RequestBody AddColorRequest request) {
        ProductSkuDto dto = productService.addColorToVariant(productCode, variantCode, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm màu sắc thành công", dto));
    }

    @DeleteMapping("/{productCode}/variants/{variantCode}/colors/{colorCode}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> removeColor(
            @PathVariable String productCode,
            @PathVariable String variantCode,
            @PathVariable String colorCode) {
        productService.removeColorFromVariant(productCode, variantCode, colorCode);
        return ResponseEntity.ok(ApiResponse.success("Xóa màu sắc thành công", null));
    }

    @PutMapping("/skus/{sku}/stock")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductSkuDto>> updateSkuStock(
            @PathVariable String sku,
            @RequestBody UpdateStockRequest request) {
        ProductSkuDto dto = productService.updateSkuStock(sku, request.getStockQuantity());
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tồn kho thành công", dto));
    }
}
