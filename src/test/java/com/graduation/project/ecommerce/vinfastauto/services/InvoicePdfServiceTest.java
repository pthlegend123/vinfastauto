package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Invoice;
import com.graduation.project.ecommerce.vinfastauto.entities.MasterColor;
import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.InvoiceType;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class InvoicePdfServiceTest {

    private final InvoicePdfService invoicePdfService = new InvoicePdfService();

    @Test
    @DisplayName("generate_validInvoice_returnsReadablePdf")
    void generate_validInvoice_returnsReadablePdf() throws IOException {
        byte[] pdf = invoicePdfService.generate(invoice());

        assertThat(new String(Arrays.copyOf(pdf, 4), StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        try (PDDocument document = Loader.loadPDF(pdf)) {
            assertThat(document.getNumberOfPages()).isEqualTo(1);
        }
    }

    private Invoice invoice() {
        Product product = Product.builder()
                .productCode("PROD-1")
                .name("VinFast VF 8")
                .build();
        ProductVariant variant = ProductVariant.builder()
                .variantCode("VAR-1")
                .variantName("Plus")
                .product(product)
                .build();
        MasterColor color = MasterColor.builder()
                .colorCode("WHITE")
                .colorName("Trắng ngọc trai")
                .colorHex("#ffffff")
                .build();
        ProductSku sku = ProductSku.builder()
                .sku("VF8-PLUS-WHITE")
                .variant(variant)
                .color(color)
                .build();
        Customer customer = Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyễn Văn A")
                .phone("0900000000")
                .email("nguyenvana@example.com")
                .address("Hà Nội")
                .build();
        Order order = Order.builder()
                .orderCode("ORD-1")
                .customer(customer)
                .productSku(sku)
                .depositAmount(BigDecimal.valueOf(50_000_000L))
                .totalPrice(BigDecimal.valueOf(1_000_000_000L))
                .status(OrderStatus.DEPOSIT_PAID)
                .createdAt(LocalDateTime.of(2026, 6, 16, 9, 0))
                .build();
        return Invoice.builder()
                .invoiceCode("INV-1")
                .order(order)
                .invoiceType(InvoiceType.DEPOSIT)
                .amount(BigDecimal.valueOf(50_000_000L))
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .bankTransactionId("VNP123")
                .transferContent("Thanh toán đặt cọc đơn ORD-1")
                .status(InvoiceStatus.PAID)
                .createdAt(LocalDateTime.of(2026, 6, 16, 9, 30))
                .build();
    }
}
