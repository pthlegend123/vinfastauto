package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductSkuRepository productSkuRepository;

    public void reserveOne(String skuCode) {
        ProductSku sku = productSkuRepository.findBySkuForUpdate(skuCode)
                .orElseThrow(() -> new AppException(ErrorCode.SKU_NOT_FOUND));
        int currentStock = sku.getStockQuantity() == null ? 0 : sku.getStockQuantity();
        if (currentStock <= 0) {
            throw new AppException(ErrorCode.PRODUCT_OUT_OF_STOCK);
        }
        sku.setStockQuantity(currentStock - 1);
        productSkuRepository.save(sku);
    }

    public void releaseOne(String skuCode) {
        ProductSku sku = productSkuRepository.findBySkuForUpdate(skuCode)
                .orElseThrow(() -> new AppException(ErrorCode.SKU_NOT_FOUND));
        int currentStock = sku.getStockQuantity() == null ? 0 : sku.getStockQuantity();
        sku.setStockQuantity(currentStock + 1);
        productSkuRepository.save(sku);
    }
}
