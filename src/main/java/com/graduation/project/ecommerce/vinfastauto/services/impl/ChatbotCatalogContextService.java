package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductSkuDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.ProductVariantDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ChatbotMessageRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import com.graduation.project.ecommerce.vinfastauto.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ChatbotCatalogContextService {

    private static final int MAX_PRODUCTS_IN_CONTEXT = 6;
    private static final int MAX_VARIANTS_PER_PRODUCT = 4;
    private static final int MAX_QUICK_ANSWER_ITEMS = 6;
    private static final Pattern PRICE_PATTERN = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(ty|ti|trieu|tr|m|million|b|billion)");

    private final ProductService productService;

    public String buildCatalogContext(String message) {
        try {
            List<ProductDto> products = loadProducts();
            if (products == null || products.isEmpty()) {
                return "Du lieu san pham hien tai chua co san.";
            }
            String normalizedMessage = normalize(message);
            ProductType productType = explicitProductType(normalizedMessage);
            List<ProductDto> candidates = products.stream()
                    .filter(product -> productType == null || productType.equals(product.getType()))
                    .toList();
            if (candidates.isEmpty()) {
                candidates = products;
            }

            List<ProductDto> selectedProducts = candidates.stream()
                    .sorted(contextComparator(normalizedMessage))
                    .limit(MAX_PRODUCTS_IN_CONTEXT)
                    .toList();
            return formatProducts(selectedProducts);
        } catch (Exception ex) {
            return "Khong doc duoc du lieu san pham tai thoi diem nay. Neu hoi ve gia, mau hoac ton kho, hay bao khach lien he tu van vien de kiem tra lai.";
        }
    }

    public String buildQuickAnswer(String message) {
        return buildQuickAnswer(message, List.of());
    }

    public String buildQuickAnswer(String message, List<ChatbotMessageRequest.ChatMessage> history) {
        try {
            List<ProductDto> products = loadProducts();
            if (products.isEmpty()) {
                return null;
            }

            String normalizedMessage = normalize(message);
            BigDecimal budget = extractBudget(normalizedMessage);
            if (budget == null && isBudgetFollowUp(normalizedMessage)) {
                budget = findRecentUserBudget(history);
            }
            if (budget != null && isBudgetQuestion(normalizedMessage)) {
                return formatBudgetAnswer(products, budget, normalizedMessage);
            }
            if (isLongestRangeQuestion(normalizedMessage)) {
                return formatLongestRangeAnswer(products, normalizedMessage);
            }

            ProductDto product = findBestProduct(products, normalizedMessage).orElse(null);
            if (product == null) {
                return null;
            }
            if (isVariantQuestion(normalizedMessage)) {
                return formatVariantAnswer(product);
            }
            if (isColorStockQuestion(normalizedMessage)) {
                return formatColorStockAnswer(product);
            }
            if (isPriceQuestion(normalizedMessage)) {
                return formatPriceAnswer(product);
            }
            return null;
        } catch (Exception ex) {
            return null;
        }
    }

    private List<ProductDto> loadProducts() {
        PagedResponse<ProductDto> response = productService.getAllProducts(0, 100, "productCode", "asc");
        if (response == null || response.getContent() == null) {
            return List.of();
        }
        return response.getContent();
    }

    private String formatProducts(List<ProductDto> products) {
        StringBuilder builder = new StringBuilder("Du lieu san pham/tien ich hien tai:\n");
        for (ProductDto product : products) {
            builder.append("- ")
                    .append(nullToDash(product.getName()))
                    .append(" (").append(nullToDash(product.getProductCode())).append(", ")
                    .append(product.getType()).append(")");
            if (StringUtils.hasText(product.getDescription())) {
                builder.append(": ").append(product.getDescription());
            }
            builder.append('\n');

            List<ProductVariantDto> variants = product.getVariants() == null ? List.of() : product.getVariants();
            variants.stream().limit(MAX_VARIANTS_PER_PRODUCT).forEach(variant -> {
                builder.append("  + ")
                        .append(nullToDash(variant.getVariantName()))
                        .append(": gia ").append(formatPrice(variant.getPrice()))
                        .append(", pin ").append(nullToDash(variant.getBatteryCapacity()))
                        .append(", tam xa ").append(variant.getRangePerCharge() == null ? "chua ro" : variant.getRangePerCharge() + " km");

                List<ProductSkuDto> skus = variant.getSkus() == null ? List.of() : variant.getSkus();
                if (!skus.isEmpty()) {
                    String colors = skus.stream()
                            .limit(8)
                            .map(sku -> {
                                String colorName = sku.getColor() == null ? "khong ro mau" : sku.getColor().getColorName();
                                int stock = sku.getStockQuantity() == null ? 0 : sku.getStockQuantity();
                                return colorName + " con " + stock + " xe";
                            })
                            .reduce((left, right) -> left + "; " + right)
                            .orElse("chua co mau");
                    builder.append(", mau/ton kho: ").append(colors);
                } else {
                    builder.append(", chua co mau/SKU");
                }
                builder.append('\n');
            });
        }
        return builder.toString();
    }

    private int score(ProductDto product, String normalizedMessage) {
        int score = 0;
        if (ProductType.CAR.equals(product.getType()) && hasAny(normalizedMessage, "o to", "oto", "xe hoi", "car")) {
            score += 6;
        }
        if (ProductType.MOTORCYCLE.equals(product.getType()) && hasAny(normalizedMessage, "xe may", "motor", "moto", "scooter")) {
            score += 6;
        }
        score += containsScore(normalizedMessage, product.getName(), 12);
        score += containsScore(normalizedMessage, product.getProductCode(), 8);
        score += containsScore(normalizedMessage, productModelCode(product), 10);
        score += containsScore(normalizedMessage, spacedModelCode(productModelCode(product)), 10);
        if (product.getVariants() != null) {
            for (ProductVariantDto variant : product.getVariants()) {
                score += containsScore(normalizedMessage, variant.getVariantName(), 5);
                if (variant.getSkus() != null) {
                    for (ProductSkuDto sku : variant.getSkus()) {
                        if (sku.getColor() != null) {
                            score += containsScore(normalizedMessage, sku.getColor().getColorName(), 2);
                        }
                    }
                }
            }
        }
        return score;
    }

    private Comparator<ProductDto> contextComparator(String normalizedMessage) {
        if (isLongestRangeQuestion(normalizedMessage)) {
            return Comparator.comparingInt(this::maxRangePerCharge).reversed()
                    .thenComparing(Comparator.comparingInt((ProductDto product) -> score(product, normalizedMessage)).reversed());
        }
        BigDecimal budget = extractBudget(normalizedMessage);
        if (budget != null) {
            return Comparator.comparingInt((ProductDto product) -> hasVariantUnderBudget(product, budget) ? 1 : 0).reversed()
                    .thenComparing(Comparator.comparingInt((ProductDto product) -> score(product, normalizedMessage)).reversed())
                    .thenComparing(product -> minVariantPrice(product).orElse(BigDecimal.valueOf(Long.MAX_VALUE)));
        }
        return Comparator.comparingInt((ProductDto product) -> score(product, normalizedMessage)).reversed();
    }

    private int containsScore(String normalizedMessage, String value, int points) {
        if (!StringUtils.hasText(value)) {
            return 0;
        }
        String normalizedValue = normalize(value);
        if (normalizedMessage.contains(normalizedValue)) {
            return points;
        }
        return compact(normalizedMessage).contains(compact(normalizedValue)) ? points : 0;
    }

    private Optional<ProductDto> findBestProduct(List<ProductDto> products, String normalizedMessage) {
        return products.stream()
                .map(product -> new ProductMatch(product, score(product, normalizedMessage)))
                .filter(match -> match.score() > 0)
                .max(Comparator.comparingInt(ProductMatch::score))
                .map(ProductMatch::product);
    }

    private boolean isVariantQuestion(String normalizedMessage) {
        return hasAny(normalizedMessage, "phien ban", "may ban", "bao nhieu ban", "co may", "ban nao");
    }

    private boolean isPriceQuestion(String normalizedMessage) {
        return hasAny(normalizedMessage, "gia", "bao nhieu tien", "bao nhieu", "muc gia");
    }

    private boolean isColorStockQuestion(String normalizedMessage) {
        return hasAny(normalizedMessage, "mau", "ton kho", "con hang", "con xe", "so luong");
    }

    private boolean isLongestRangeQuestion(String normalizedMessage) {
        return hasAny(normalizedMessage, "chay xa", "di xa", "tam xa lon nhat", "tam xa cao nhat", "xa nhat")
                || (hasAny(normalizedMessage, "tam xa", "quang duong", "di duoc", "chay duoc")
                && hasAny(normalizedMessage, "nhat", "cao", "lon"));
    }

    private String formatVariantAnswer(ProductDto product) {
        List<ProductVariantDto> variants = safeVariants(product);
        if (variants.isEmpty()) {
            return product.getName() + " hien chua co thong tin phien ban trong he thong.";
        }

        StringBuilder builder = new StringBuilder();
        builder.append(product.getName())
                .append(" hien co ")
                .append(variants.size())
                .append(" phien ban:\n");
        variants.stream()
                .limit(MAX_QUICK_ANSWER_ITEMS)
                .forEach(variant -> builder.append("- ").append(formatVariantLine(variant)).append('\n'));
        builder.append("Anh/chi co the chon tung mau o trang chi tiet xe de xem anh va ton kho theo mau.");
        return builder.toString().trim();
    }

    private String formatPriceAnswer(ProductDto product) {
        List<ProductVariantDto> variants = safeVariants(product);
        if (variants.isEmpty()) {
            return product.getName() + " hien chua co thong tin gia trong he thong.";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Gia hien tai cua ").append(product.getName()).append(":\n");
        variants.stream()
                .limit(MAX_QUICK_ANSWER_ITEMS)
                .forEach(variant -> builder.append("- ").append(formatVariantLine(variant)).append('\n'));
        return builder.toString().trim();
    }

    private String formatColorStockAnswer(ProductDto product) {
        List<String> colorLines = new ArrayList<>();
        for (ProductVariantDto variant : safeVariants(product)) {
            for (ProductSkuDto sku : safeSkus(variant)) {
                String colorName = sku.getColor() == null ? "mau chua ro" : sku.getColor().getColorName();
                int stock = sku.getStockQuantity() == null ? 0 : sku.getStockQuantity();
                colorLines.add("- " + nullToDash(variant.getVariantName()) + " - " + colorName + ": con " + stock + " xe");
            }
        }
        if (colorLines.isEmpty()) {
            return product.getName() + " hien chua co du lieu mau/ton kho trong he thong.";
        }
        return "Mau va ton kho hien tai cua " + product.getName() + ":\n"
                + String.join("\n", colorLines.stream().limit(MAX_QUICK_ANSWER_ITEMS).toList())
                + "\nSo luong co the thay doi theo thoi gian, anh/chi nen kiem tra lai truoc khi dat coc.";
    }

    private String formatLongestRangeAnswer(List<ProductDto> products, String normalizedMessage) {
        ProductType explicitType = explicitProductType(normalizedMessage);
        List<VariantMatch> matches = products.stream()
                .filter(product -> explicitType == null || explicitType.equals(product.getType()))
                .flatMap(product -> safeVariants(product).stream()
                        .filter(variant -> variant.getRangePerCharge() != null)
                        .map(variant -> new VariantMatch(product, variant)))
                .sorted(Comparator.comparingInt((VariantMatch match) -> match.variant().getRangePerCharge()).reversed())
                .limit(MAX_QUICK_ANSWER_ITEMS)
                .toList();

        if (matches.isEmpty()) {
            return "Trong du lieu hien tai, minh chua thay thong tin tam xa phu hop. Anh/chi vui long lien he nhan vien tu van de kiem tra them.";
        }

        VariantMatch best = matches.get(0);
        StringBuilder builder = new StringBuilder();
        builder.append("Theo du lieu hien tai, ")
                .append(productTypePhrase(explicitType))
                .append("chay xa nhat la ")
                .append(best.product().getName())
                .append(" ")
                .append(nullToDash(best.variant().getVariantName()))
                .append(" voi tam xa ")
                .append(best.variant().getRangePerCharge())
                .append(" km/lan sac.");

        if (matches.size() > 1) {
            builder.append("\nMot so lua chon co tam xa cao:\n");
            matches.forEach(match -> builder.append("- ")
                    .append(match.product().getName())
                    .append(" ")
                    .append(nullToDash(match.variant().getVariantName()))
                    .append(": ")
                    .append(match.variant().getRangePerCharge())
                    .append(" km/lan sac")
                    .append(match.variant().getPrice() == null ? "" : ", gia " + formatPrice(match.variant().getPrice()))
                    .append('\n'));
        }

        return builder.toString().trim();
    }

    private String formatBudgetAnswer(List<ProductDto> products, BigDecimal budget, String normalizedMessage) {
        List<VariantMatch> allMatches = products.stream()
                .flatMap(product -> safeVariants(product).stream()
                        .filter(variant -> variant.getPrice() != null && variant.getPrice().compareTo(budget) <= 0)
                        .map(variant -> new VariantMatch(product, variant)))
                .sorted(Comparator.comparing(match -> match.variant().getPrice()))
                .toList();

        ProductType explicitType = explicitProductType(normalizedMessage);
        if (explicitType != null) {
            List<VariantMatch> typeMatches = allMatches.stream()
                    .filter(match -> explicitType.equals(match.product().getType()))
                    .toList();
            if (typeMatches.isEmpty()) {
                return formatNoBudgetMatchAnswer(products, budget, explicitType);
            }
            return formatBudgetMatches(typeMatches, budget, explicitType);
        }

        List<VariantMatch> carMatches = allMatches.stream()
                .filter(match -> ProductType.CAR.equals(match.product().getType()))
                .toList();
        List<VariantMatch> matches = (carMatches.isEmpty() ? allMatches : carMatches).stream()
                .limit(MAX_QUICK_ANSWER_ITEMS)
                .toList();

        if (matches.isEmpty()) {
            return "Trong du lieu hien tai, minh chua thay mau xe nao duoi " + formatPrice(budget)
                    + ". Anh/chi co the tang ngan sach hoac lien he tu van vien de kiem tra uu dai moi nhat.";
        }

        return formatBudgetMatches(matches, budget, null);
    }

    private String formatBudgetMatches(List<VariantMatch> matches, BigDecimal budget, ProductType productType) {
        StringBuilder builder = new StringBuilder();
        builder.append("Cac lua chon ")
                .append(productTypeLabel(productType))
                .append("trong du lieu hien tai duoi ")
                .append(formatPrice(budget))
                .append(":\n");
        matches.forEach(match -> builder.append("- ")
                .append(match.product().getName())
                .append(" ")
                .append(nullToDash(match.variant().getVariantName()))
                .append(": ")
                .append(formatPrice(match.variant().getPrice()))
                .append(", tam xa ")
                .append(match.variant().getRangePerCharge() == null ? "chua ro" : match.variant().getRangePerCharge() + " km")
                .append('\n'));
        return builder.toString().trim();
    }

    private String formatNoBudgetMatchAnswer(List<ProductDto> products, BigDecimal budget, ProductType productType) {
        Optional<VariantMatch> nearestOption = products.stream()
                .filter(product -> productType.equals(product.getType()))
                .flatMap(product -> safeVariants(product).stream()
                        .filter(variant -> variant.getPrice() != null)
                        .map(variant -> new VariantMatch(product, variant)))
                .min(Comparator.comparing(match -> match.variant().getPrice()));

        String label = productType == ProductType.CAR ? "o to" : "xe may dien";
        StringBuilder builder = new StringBuilder();
        builder.append("Trong du lieu hien tai, minh chua thay ")
                .append(label)
                .append(" nao duoi ")
                .append(formatPrice(budget))
                .append(".");
        nearestOption.ifPresent(match -> builder.append("\nLua chon ")
                .append(label)
                .append(" gan nhat la ")
                .append(match.product().getName())
                .append(" ")
                .append(nullToDash(match.variant().getVariantName()))
                .append(" tu ")
                .append(formatPrice(match.variant().getPrice()))
                .append("."));
        builder.append("\nAnh/chi co the tang ngan sach hoac lien he nhan vien tu van de kiem tra uu dai moi nhat.");
        return builder.toString();
    }

    private boolean isBudgetQuestion(String normalizedMessage) {
        return hasAny(normalizedMessage,
                "duoi", "nho hon", "tam", "khoang", "toi da", "ngan sach", "co ", "mua", "chon", "hop ly", "tu van");
    }

    private boolean isBudgetFollowUp(String normalizedMessage) {
        return hasAny(normalizedMessage, "muon mua", "mua", "chon", "tu van", "hop ly", "o to", "oto", "xe hoi", "xe may");
    }

    private BigDecimal findRecentUserBudget(List<ChatbotMessageRequest.ChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return null;
        }
        for (int index = history.size() - 1; index >= 0; index--) {
            ChatbotMessageRequest.ChatMessage message = history.get(index);
            if (message == null || !"user".equalsIgnoreCase(message.getRole())) {
                continue;
            }
            BigDecimal budget = extractBudget(normalize(message.getContent()));
            if (budget != null) {
                return budget;
            }
        }
        return null;
    }

    private ProductType explicitProductType(String normalizedMessage) {
        if (hasAny(normalizedMessage, "xe may", "motor", "moto", "scooter")) {
            return ProductType.MOTORCYCLE;
        }
        if (hasAny(normalizedMessage, "o to", "oto", "xe hoi", "car")) {
            return ProductType.CAR;
        }
        return null;
    }

    private String productTypeLabel(ProductType productType) {
        if (productType == ProductType.CAR) {
            return "o to ";
        }
        if (productType == ProductType.MOTORCYCLE) {
            return "xe may dien ";
        }
        return "";
    }

    private String productTypePhrase(ProductType productType) {
        if (productType == ProductType.CAR) {
            return "o to ";
        }
        if (productType == ProductType.MOTORCYCLE) {
            return "xe may dien ";
        }
        return "mau xe ";
    }

    private String formatVariantLine(ProductVariantDto variant) {
        return nullToDash(variant.getVariantName())
                + ": " + formatPrice(variant.getPrice())
                + ", pin " + nullToDash(variant.getBatteryCapacity())
                + ", tam xa " + (variant.getRangePerCharge() == null ? "chua ro" : variant.getRangePerCharge() + " km")
                + formatStockSummary(variant);
    }

    private String formatStockSummary(ProductVariantDto variant) {
        List<ProductSkuDto> skus = safeSkus(variant);
        if (skus.isEmpty()) {
            return ", chua co mau/SKU";
        }
        int totalStock = skus.stream()
                .map(ProductSkuDto::getStockQuantity)
                .mapToInt(stock -> stock == null ? 0 : stock)
                .sum();
        return ", tong ton " + totalStock + " xe";
    }

    private BigDecimal extractBudget(String normalizedMessage) {
        Matcher matcher = PRICE_PATTERN.matcher(normalizedMessage);
        while (matcher.find()) {
            BigDecimal amount = new BigDecimal(matcher.group(1).replace(',', '.'));
            String unit = matcher.group(2);
            if (unit.startsWith("ty") || unit.startsWith("ti") || unit.startsWith("b")) {
                return amount.multiply(BigDecimal.valueOf(1_000_000_000L));
            }
            if (unit.startsWith("tr") || unit.equals("m") || unit.startsWith("million")) {
                return amount.multiply(BigDecimal.valueOf(1_000_000L));
            }
        }
        return null;
    }

    private boolean hasAny(String normalizedMessage, String... keywords) {
        for (String keyword : keywords) {
            if (normalizedMessage.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private int maxRangePerCharge(ProductDto product) {
        return safeVariants(product).stream()
                .map(ProductVariantDto::getRangePerCharge)
                .filter(range -> range != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
    }

    private boolean hasVariantUnderBudget(ProductDto product, BigDecimal budget) {
        return safeVariants(product).stream()
                .anyMatch(variant -> variant.getPrice() != null && variant.getPrice().compareTo(budget) <= 0);
    }

    private Optional<BigDecimal> minVariantPrice(ProductDto product) {
        return safeVariants(product).stream()
                .map(ProductVariantDto::getPrice)
                .filter(price -> price != null)
                .min(BigDecimal::compareTo);
    }

    private List<ProductVariantDto> safeVariants(ProductDto product) {
        return product.getVariants() == null ? List.of() : product.getVariants();
    }

    private List<ProductSkuDto> safeSkus(ProductVariantDto variant) {
        return variant.getSkus() == null ? List.of() : variant.getSkus();
    }

    private String productModelCode(ProductDto product) {
        if (!StringUtils.hasText(product.getProductCode())) {
            return "";
        }
        String productCode = product.getProductCode();
        int dashIndex = productCode.lastIndexOf('-');
        return dashIndex >= 0 ? productCode.substring(dashIndex + 1) : productCode;
    }

    private String spacedModelCode(String modelCode) {
        if (!StringUtils.hasText(modelCode)) {
            return "";
        }
        return modelCode.replaceAll("([A-Za-z]+)(\\d+)", "$1 $2");
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) {
            return "lien he";
        }
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN")).format(price);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }

    private String compact(String value) {
        return value == null ? "" : value.replaceAll("[^a-z0-9]", "");
    }

    private String nullToDash(String value) {
        return StringUtils.hasText(value) ? value : "chua ro";
    }

    private record ProductMatch(ProductDto product, int score) {
    }

    private record VariantMatch(ProductDto product, ProductVariantDto variant) {
    }
}
