package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private ProductSkuRepository productSkuRepository;

    @InjectMocks private InventoryService inventoryService;

    @Test
    @DisplayName("reserveOne_positiveStock_decrementsAndSaves")
    void reserveOne_positiveStock_decrementsAndSaves() {
        ProductSku sku = ProductSku.builder().sku("SKU-1").stockQuantity(2).build();
        when(productSkuRepository.findBySkuForUpdate("SKU-1")).thenReturn(Optional.of(sku));

        inventoryService.reserveOne("SKU-1");

        assertThat(sku.getStockQuantity()).isEqualTo(1);
        verify(productSkuRepository).save(sku);
    }

    @Test
    @DisplayName("reserveOne_zeroStock_throwsOutOfStock")
    void reserveOne_zeroStock_throwsOutOfStock() {
        ProductSku sku = ProductSku.builder().sku("SKU-1").stockQuantity(0).build();
        when(productSkuRepository.findBySkuForUpdate("SKU-1")).thenReturn(Optional.of(sku));

        assertThatThrownBy(() -> inventoryService.reserveOne("SKU-1"))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.PRODUCT_OUT_OF_STOCK);
    }

    @Test
    @DisplayName("releaseOne_existingSku_incrementsAndSaves")
    void releaseOne_existingSku_incrementsAndSaves() {
        ProductSku sku = ProductSku.builder().sku("SKU-1").stockQuantity(1).build();
        when(productSkuRepository.findBySkuForUpdate("SKU-1")).thenReturn(Optional.of(sku));

        inventoryService.releaseOne("SKU-1");

        assertThat(sku.getStockQuantity()).isEqualTo(2);
        verify(productSkuRepository).save(sku);
    }
}
