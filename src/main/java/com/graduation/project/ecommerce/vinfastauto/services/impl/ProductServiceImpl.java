package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.MasterColorDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductSkuDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.AddColorRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CreateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ProductVariantRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProductRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Car;
import com.graduation.project.ecommerce.vinfastauto.entities.MasterColor;
import com.graduation.project.ecommerce.vinfastauto.entities.Motorcycle;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductImage;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.MasterColorMapper;
import com.graduation.project.ecommerce.vinfastauto.mappers.ProductMapper;
import com.graduation.project.ecommerce.vinfastauto.mappers.ProductSkuMapper;
import com.graduation.project.ecommerce.vinfastauto.mappers.ProductVariantMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CarRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.MasterColorRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.MotorcycleRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductImageRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductVariantRepository;
import com.graduation.project.ecommerce.vinfastauto.services.CloudinaryService;
import com.graduation.project.ecommerce.vinfastauto.services.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private static final int LOW_STOCK_THRESHOLD = 2;

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final CarRepository carRepository;
    private final MotorcycleRepository motorcycleRepository;
    private final MasterColorRepository masterColorRepository;
    private final ProductSkuRepository productSkuRepository;
    private final ProductMapper productMapper;
    private final ProductVariantMapper productVariantMapper;
    private final MasterColorMapper masterColorMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductDto> getAllProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(pageable);

        List<ProductDto> content = productPage.getContent().stream()
                .map(productMapper::toDto)
                .toList();

        return PagedResponse.<ProductDto>builder()
                .content(content)
                .pageNumber(productPage.getNumber())
                .pageSize(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .last(productPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductByCode(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return productMapper.toDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductDto> getAllProductsInternal(int page, int size, String search, String stockAlert) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("productCode").ascending());
        String normalizedStockAlert = normalizeStockAlert(stockAlert);
        Page<Product> productPage;
        if (normalizedStockAlert == null) {
            productPage = productRepository.searchInternalProducts(search, pageable);
        } else if ("LOW".equals(normalizedStockAlert)) {
            productPage = productRepository.searchInternalProductsLowStock(search, LOW_STOCK_THRESHOLD, pageable);
        } else if ("OUT".equals(normalizedStockAlert)) {
            productPage = productRepository.searchInternalProductsOutOfStock(search, pageable);
        } else {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        List<ProductDto> content = productPage.getContent().stream()
                .map(productMapper::toDto)
                .toList();

        return PagedResponse.<ProductDto>builder()
                .content(content)
                .pageNumber(productPage.getNumber())
                .pageSize(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .last(productPage.isLast())
                .build();
    }

    private String normalizeStockAlert(String stockAlert) {
        if (!StringUtils.hasText(stockAlert)) {
            return null;
        }
        return stockAlert.trim().toUpperCase();
    }

    @Override
    @Transactional
    public ProductDto createProduct(CreateProductRequest request) {
        String productCode = generateProductCode();

        Product product = Product.builder()
                .productCode(productCode)
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .build();

        productRepository.save(product);

        if (request.getType() == ProductType.CAR && request.getCarSpec() != null) {
            CreateProductRequest.CarSpecRequest spec = request.getCarSpec();
            Car car = Car.builder()
                    .productCode(productCode)
                    .seatingCapacity(spec.getSeatingCapacity())
                    .drivetrain(spec.getDrivetrain())
                    .adasLevel(spec.getAdasLevel())
                    .airbags(spec.getAirbags())
                    .build();
            carRepository.save(car);
        } else if (request.getType() == ProductType.MOTORCYCLE && request.getMotorcycleSpec() != null) {
            CreateProductRequest.MotorcycleSpecRequest spec = request.getMotorcycleSpec();
            Motorcycle motorcycle = Motorcycle.builder()
                    .productCode(productCode)
                    .motorPower(spec.getMotorPower())
                    .waterproofStandard(spec.getWaterproofStandard())
                    .trunkVolume(spec.getTrunkVolume())
                    .build();
            motorcycleRepository.save(motorcycle);
        }

        if (request.getVariants() != null) {
            for (CreateProductRequest.VariantRequest vr : request.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .variantCode(generateVariantCode())
                        .productCode(productCode)
                        .variantName(vr.getVariantName())
                        .batteryCapacity(vr.getBatteryCapacity())
                        .rangePerCharge(vr.getRangePerCharge())
                        .price(vr.getPrice())
                        .build();
                productVariantRepository.save(variant);
            }
        }

        return productMapper.toDto(productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND)));
    }

    @Override
    @Transactional
    public ProductDto updateProduct(String productCode, UpdateProductRequest request) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        productRepository.save(product);

        if (request.getCarSpec() != null && product.getType() == ProductType.CAR) {
            UpdateProductRequest.CarSpecUpdate spec = request.getCarSpec();
            Car car = carRepository.findByProductCode(productCode).orElse(
                    Car.builder().productCode(productCode).build());
            if (spec.getSeatingCapacity() != null) car.setSeatingCapacity(spec.getSeatingCapacity());
            if (spec.getDrivetrain() != null) car.setDrivetrain(spec.getDrivetrain());
            if (spec.getAdasLevel() != null) car.setAdasLevel(spec.getAdasLevel());
            if (spec.getAirbags() != null) car.setAirbags(spec.getAirbags());
            carRepository.save(car);
        }

        if (request.getMotorcycleSpec() != null && product.getType() == ProductType.MOTORCYCLE) {
            UpdateProductRequest.MotorcycleSpecUpdate spec = request.getMotorcycleSpec();
            Motorcycle motorcycle = motorcycleRepository.findByProductCode(productCode).orElse(
                    Motorcycle.builder().productCode(productCode).build());
            if (spec.getMotorPower() != null) motorcycle.setMotorPower(spec.getMotorPower());
            if (spec.getWaterproofStandard() != null) motorcycle.setWaterproofStandard(spec.getWaterproofStandard());
            if (spec.getTrunkVolume() != null) motorcycle.setTrunkVolume(spec.getTrunkVolume());
            motorcycleRepository.save(motorcycle);
        }

        return productMapper.toDto(productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND)));
    }

    @Override
    @Transactional
    public void deleteProduct(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        productRepository.delete(product);
    }

    @Override
    @Transactional
    public ProductVariantDto addVariant(String productCode, ProductVariantRequest request) {
        if (!productRepository.existsByProductCode(productCode))
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        ProductVariant variant = ProductVariant.builder()
                .variantCode(generateVariantCode())
                .productCode(productCode)
                .variantName(request.getVariantName())
                .batteryCapacity(request.getBatteryCapacity())
                .rangePerCharge(request.getRangePerCharge())
                .price(request.getPrice())
                .build();

        return productVariantMapper.toDto(productVariantRepository.save(variant));
    }

    @Override
    @Transactional
    public ProductVariantDto updateVariant(String productCode, String variantCode, ProductVariantRequest request) {
        if (!productRepository.existsByProductCode(productCode))
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        ProductVariant variant = productVariantRepository.findByVariantCode(variantCode)
                .filter(v -> v.getProductCode().equals(productCode))
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

        if (request.getVariantName() != null) variant.setVariantName(request.getVariantName());
        if (request.getBatteryCapacity() != null) variant.setBatteryCapacity(request.getBatteryCapacity());
        if (request.getRangePerCharge() != null) variant.setRangePerCharge(request.getRangePerCharge());
        if (request.getPrice() != null) variant.setPrice(request.getPrice());

        return productVariantMapper.toDto(productVariantRepository.save(variant));
    }

    @Override
    @Transactional
    public void deleteVariant(String productCode, String variantCode) {
        if (!productRepository.existsByProductCode(productCode))
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        ProductVariant variant = productVariantRepository.findByVariantCode(variantCode)
                .filter(v -> v.getProductCode().equals(productCode))
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

        productVariantRepository.delete(variant);
    }

    @Override
    @Transactional
    public String uploadVariantImage(String variantCode, String sku, MultipartFile file, boolean isThumbnail) {
        if (!productVariantRepository.existsByVariantCode(variantCode))
            throw new AppException(ErrorCode.VARIANT_NOT_FOUND);

        String imageUrl;
        try {
            imageUrl = cloudinaryService.uploadImage(file);
        } catch (IOException e) {
            log.error("Cloudinary upload failed for variantCode={}", variantCode, e);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED);
        }

        int displayOrder = productImageRepository.findBySku(sku).size();
        ProductImage image = ProductImage.builder()
                .sku(sku)
                .imageUrl(imageUrl)
                .isThumbnail(isThumbnail)
                .displayOrder(displayOrder)
                .build();

        productImageRepository.save(image);
        return imageUrl;
    }

    @Override
    @Transactional
    public void deleteProductImage(Integer imageId) {
        ProductImage image = productImageRepository.findById(imageId)
                .orElseThrow(() -> new AppException(ErrorCode.IMAGE_NOT_FOUND));
        productImageRepository.delete(image);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MasterColorDto> getAllMasterColors() {
        return masterColorRepository.findAll().stream()
                .map(masterColorMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductSkuDto addColorToVariant(String productCode, String variantCode, AddColorRequest request) {
        if (!productRepository.existsByProductCode(productCode))
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        ProductVariant variant = productVariantRepository.findByVariantCode(variantCode)
                .filter(v -> v.getProductCode().equals(productCode))
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

        MasterColor masterColor;
        if (request.getColorCode() == null || request.getColorCode().isBlank()) {
            String colorCode = generateColorCode();
            masterColor = MasterColor.builder()
                    .colorCode(colorCode)
                    .colorName(request.getColorName())
                    .colorHex(request.getColorHex())
                    .colorHex2(request.getColorHex2())
                    .build();
            masterColorRepository.save(masterColor);
        } else {
            masterColor = masterColorRepository.findByColorCode(request.getColorCode())
                    .orElseThrow(() -> new AppException(ErrorCode.COLOR_NOT_FOUND));
        }

        if (productSkuRepository.findByVariantCodeAndColorCode(variantCode, masterColor.getColorCode()).isPresent())
            throw new AppException(ErrorCode.SKU_DUPLICATE_COLOR);

        ProductSku sku = ProductSku.builder()
                .sku(generateSkuCode())
                .variantCode(variant.getVariantCode())
                .colorCode(masterColor.getColorCode())
                .stockQuantity(0)
                .build();

        return productSkuMapper.toDto(productSkuRepository.save(sku));
    }

    @Override
    @Transactional
    public void removeColorFromVariant(String productCode, String variantCode, String colorCode) {
        if (!productRepository.existsByProductCode(productCode))
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        if (!productVariantRepository.findByVariantCode(variantCode)
                .map(v -> v.getProductCode().equals(productCode))
                .orElse(false))
            throw new AppException(ErrorCode.VARIANT_NOT_FOUND);

        ProductSku sku = productSkuRepository.findByVariantCodeAndColorCode(variantCode, colorCode)
                .orElseThrow(() -> new AppException(ErrorCode.SKU_NOT_FOUND));

        productSkuRepository.delete(sku);
    }

    @Override
    @Transactional
    public ProductSkuDto updateSkuStock(String sku, Integer stockQuantity) {
        if (stockQuantity == null || stockQuantity < 0)
            throw new AppException(ErrorCode.INVALID_REQUEST);

        ProductSku productSku = productSkuRepository.findBySku(sku)
                .orElseThrow(() -> new AppException(ErrorCode.SKU_NOT_FOUND));

        productSku.setStockQuantity(stockQuantity);
        return productSkuMapper.toDto(productSkuRepository.save(productSku));
    }

    private String generateProductCode() {
        String code;
        do {
            code = "PRD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (productRepository.existsByProductCode(code));
        return code;
    }

    private String generateVariantCode() {
        String code;
        do {
            code = "VAR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (productVariantRepository.existsByVariantCode(code));
        return code;
    }

    private String generateSkuCode() {
        String code;
        do {
            code = "SKU-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (productSkuRepository.existsBySku(code));
        return code;
    }

    private String generateColorCode() {
        String code;
        do {
            code = "CLR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (masterColorRepository.existsByColorCode(code));
        return code;
    }
}
