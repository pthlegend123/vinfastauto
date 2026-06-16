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
import com.graduation.project.ecommerce.vinfastauto.enums.PaymentMethod;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Slf4j
public class InvoicePdfService {

    private static final float MARGIN = 48f;
    private static final float LINE_HEIGHT = 15f;
    private static final float GOVERNMENT_FONT_SIZE = 12f;
    private static final float MOTTO_FONT_SIZE = 11f;
    private static final float TITLE_FONT_SIZE = 18f;
    private static final float SUBTITLE_FONT_SIZE = 9f;
    private static final float SECTION_FONT_SIZE = 11f;
    private static final float BODY_FONT_SIZE = 9.5f;
    private static final float NOTE_FONT_SIZE = 8.5f;
    private static final float SIGNATURE_FONT_SIZE = 9.5f;
    private static final float SIGNATURE_NOTE_FONT_SIZE = 8.5f;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final String BUNDLED_REGULAR_FONT = "fonts/NotoSans-Regular.ttf";
    private static final String BUNDLED_BOLD_FONT = "fonts/NotoSans-Bold.ttf";
    private static final String REGULAR_FONT_PATH_ENV = "INVOICE_PDF_REGULAR_FONT_PATH";
    private static final String BOLD_FONT_PATH_ENV = "INVOICE_PDF_BOLD_FONT_PATH";

    private static final List<String> REGULAR_FONT_CANDIDATES = List.of(
            "C:\\Windows\\Fonts\\arial.ttf",
            "C:\\Windows\\Fonts\\tahoma.ttf",
            "/usr/share/fonts/truetype/msttcorefonts/Arial.ttf",
            "/usr/share/fonts/truetype/msttcorefonts/arial.ttf",
            "/usr/share/fonts/truetype/liberation2/LiberationSans-Regular.ttf",
            "/usr/share/fonts/liberation/LiberationSans-Regular.ttf",
            "/usr/share/fonts/TTF/LiberationSans-Regular.ttf",
            "/usr/share/fonts/TTF/DejaVuSans.ttf",
            "/usr/share/fonts/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    );

    private static final List<String> BOLD_FONT_CANDIDATES = List.of(
            "C:\\Windows\\Fonts\\arialbd.ttf",
            "C:\\Windows\\Fonts\\tahomabd.ttf",
            "/usr/share/fonts/truetype/msttcorefonts/Arial_Bold.ttf",
            "/usr/share/fonts/truetype/msttcorefonts/arialbd.ttf",
            "/usr/share/fonts/truetype/liberation2/LiberationSans-Bold.ttf",
            "/usr/share/fonts/liberation/LiberationSans-Bold.ttf",
            "/usr/share/fonts/TTF/LiberationSans-Bold.ttf",
            "/usr/share/fonts/TTF/DejaVuSans-Bold.ttf",
            "/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
    );

    private final NumberFormat currencyFormatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    public byte[] generate(Invoice invoice) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfFonts fonts = loadFonts(document);
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                renderInvoice(content, page, fonts, invoice);
            }

            document.save(out);
            return out.toByteArray();
        } catch (IOException | RuntimeException e) {
            log.error("Cannot export invoice PDF for invoiceCode={}", invoice != null ? invoice.getInvoiceCode() : null, e);
            throw new AppException(ErrorCode.INVOICE_PDF_EXPORT_FAILED);
        }
    }

    private void renderInvoice(PDPageContentStream content, PDPage page, PdfFonts fonts, Invoice invoice) throws IOException {
        float pageWidth = page.getMediaBox().getWidth();
        float y = page.getMediaBox().getHeight() - 48f;

        writeCentered(content, fonts, fonts.bold(), "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM", GOVERNMENT_FONT_SIZE, y, pageWidth);
        y -= 18f;
        writeCentered(content, fonts, fonts.bold(), "Độc lập - Tự do - Hạnh phúc", MOTTO_FONT_SIZE, y, pageWidth);
        y -= 8f;
        drawLine(content, MARGIN + 175f, y, pageWidth - MARGIN - 175f, y, Color.DARK_GRAY);

        y -= 38f;
        writeCentered(content, fonts, fonts.bold(), "HÓA ĐƠN THANH TOÁN", TITLE_FONT_SIZE, y, pageWidth);
        y -= 18f;
        writeCentered(content, fonts, fonts.regular(), "VINFAST AUTO E-COMMERCE", SUBTITLE_FONT_SIZE, y, pageWidth);

        y -= 34f;
        y = drawSectionHeader(content, fonts, "Thông tin hóa đơn", y);
        y = drawTwoColumns(content, fonts, "Mã hóa đơn", invoice.getInvoiceCode(), "Ngày xuất", formatDate(invoice.getCreatedAt()), y);
        y = drawTwoColumns(content, fonts, "Loại hóa đơn", invoiceTypeLabel(invoice.getInvoiceType()), "Trạng thái", invoiceStatusLabel(invoice.getStatus()), y);
        y = drawTwoColumns(content, fonts, "Phương thức", paymentMethodLabel(invoice.getPaymentMethod()), "Mã giao dịch", valueOrDash(invoice.getBankTransactionId()), y);

        Order order = invoice.getOrder();
        Customer customer = order != null ? order.getCustomer() : null;
        y -= 10f;
        y = drawSectionHeader(content, fonts, "Thông tin khách hàng", y);
        y = drawTwoColumns(content, fonts, "Mã khách hàng", customer != null ? customer.getCustomerCode() : null, "Họ tên", customer != null ? customer.getFullName() : null, y);
        y = drawTwoColumns(content, fonts, "Số điện thoại", customer != null ? customer.getPhone() : null, "Email", customer != null ? customer.getEmail() : null, y);
        y = drawWrappedField(content, fonts, "Địa chỉ", customer != null ? customer.getAddress() : null, y, pageWidth);

        y -= 8f;
        y = drawSectionHeader(content, fonts, "Thông tin đơn hàng", y);
        y = drawTwoColumns(content, fonts, "Mã đơn hàng", order != null ? order.getOrderCode() : null, "Ngày tạo đơn", order != null ? formatDate(order.getCreatedAt()) : null, y);
        y = drawTwoColumns(content, fonts, "Sản phẩm", productName(order), "Phiên bản", variantName(order), y);
        y = drawTwoColumns(content, fonts, "SKU", sku(order), "Màu sắc", colorName(order), y);

        y -= 12f;
        y = drawAmountTable(content, fonts, invoice, order, y, pageWidth);

        y -= 16f;
        y = drawWrappedField(content, fonts, "Nội dung chuyển khoản", invoice.getTransferContent(), y, pageWidth);

        y -= 28f;
        writeText(content, fonts, fonts.regular(), "Hóa đơn được xuất tự động từ hệ thống VinFast Auto.", MARGIN, y, NOTE_FONT_SIZE);
        y -= 14f;
        writeText(content, fonts, fonts.regular(), "Vui lòng liên hệ bộ phận hỗ trợ nếu thông tin hóa đơn cần được điều chỉnh.", MARGIN, y, NOTE_FONT_SIZE);

        float signatureY = 108f;
        writeCentered(content, fonts, fonts.bold(), "Người mua hàng", SIGNATURE_FONT_SIZE, signatureY, 180f, MARGIN);
        writeCentered(content, fonts, fonts.bold(), "Đại diện VinFast Auto", SIGNATURE_FONT_SIZE, signatureY, 180f, pageWidth - MARGIN - 180f);
        writeCentered(content, fonts, fonts.regular(), "(Ký, ghi rõ họ tên)", SIGNATURE_NOTE_FONT_SIZE, signatureY - 16f, 180f, MARGIN);
        writeCentered(content, fonts, fonts.regular(), "(Ký, ghi rõ họ tên)", SIGNATURE_NOTE_FONT_SIZE, signatureY - 16f, 180f, pageWidth - MARGIN - 180f);
    }

    private float drawSectionHeader(PDPageContentStream content, PdfFonts fonts, String title, float y) throws IOException {
        writeText(content, fonts, fonts.bold(), title, MARGIN, y, SECTION_FONT_SIZE);
        drawLine(content, MARGIN, y - 5f, PDRectangle.A4.getWidth() - MARGIN, y - 5f, new Color(220, 224, 230));
        return y - 22f;
    }

    private float drawTwoColumns(
            PDPageContentStream content,
            PdfFonts fonts,
            String leftLabel,
            String leftValue,
            String rightLabel,
            String rightValue,
            float y) throws IOException {
        drawLabelValue(content, fonts, leftLabel, leftValue, MARGIN, y, 94f);
        drawLabelValue(content, fonts, rightLabel, rightValue, 318f, y, 92f);
        return y - LINE_HEIGHT;
    }

    private float drawWrappedField(
            PDPageContentStream content,
            PdfFonts fonts,
            String label,
            String value,
            float y,
            float pageWidth) throws IOException {
        writeText(content, fonts, fonts.bold(), label + ":", MARGIN, y, BODY_FONT_SIZE);
        List<String> lines = wrapText(fonts.regular(), safe(valueOrDash(value), fonts.unicode()), BODY_FONT_SIZE, pageWidth - MARGIN - 120f);
        float currentY = y;
        for (String line : lines) {
            writeText(content, fonts, fonts.regular(), line, MARGIN + 120f, currentY, BODY_FONT_SIZE);
            currentY -= LINE_HEIGHT;
        }
        return currentY;
    }

    private float drawAmountTable(PDPageContentStream content, PdfFonts fonts, Invoice invoice, Order order, float y, float pageWidth) throws IOException {
        float left = MARGIN;
        float right = pageWidth - MARGIN;
        float rowHeight = 24f;
        float[] columns = {left, left + 210f, left + 330f, left + 430f, right};

        content.setNonStrokingColor(new Color(245, 247, 250));
        content.addRect(left, y - rowHeight + 6f, right - left, rowHeight);
        content.fill();
        content.setNonStrokingColor(Color.BLACK);

        writeText(content, fonts, fonts.bold(), "Nội dung", columns[0] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.bold(), "Số lượng", columns[1] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.bold(), "Đơn giá", columns[2] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.bold(), "Thành tiền", columns[3] + 8f, y - 10f, BODY_FONT_SIZE);
        drawLine(content, left, y - rowHeight + 6f, right, y - rowHeight + 6f, new Color(210, 214, 220));

        y -= rowHeight;
        String itemName = productName(order) + " - " + invoiceTypeLabel(invoice.getInvoiceType());
        writeText(content, fonts, fonts.regular(), itemName, columns[0] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.regular(), "1", columns[1] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.regular(), formatAmount(invoice.getAmount()), columns[2] + 8f, y - 10f, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.regular(), formatAmount(invoice.getAmount()), columns[3] + 8f, y - 10f, BODY_FONT_SIZE);
        drawLine(content, left, y - rowHeight + 6f, right, y - rowHeight + 6f, new Color(230, 233, 238));

        y -= rowHeight + 10f;
        drawLabelValue(content, fonts, "Tổng giá trị đơn", order != null ? formatAmount(order.getTotalPrice()) : "-", left + 305f, y, 96f);
        y -= LINE_HEIGHT;
        drawLabelValue(content, fonts, "Số tiền hóa đơn", formatAmount(invoice.getAmount()), left + 305f, y, 96f);
        return y - LINE_HEIGHT;
    }

    private void drawLabelValue(PDPageContentStream content, PdfFonts fonts, String label, String value, float x, float y, float labelWidth) throws IOException {
        writeText(content, fonts, fonts.bold(), label + ":", x, y, BODY_FONT_SIZE);
        writeText(content, fonts, fonts.regular(), valueOrDash(value), x + labelWidth, y, BODY_FONT_SIZE);
    }

    private void writeCentered(
            PDPageContentStream content,
            PdfFonts fonts,
            PDFont font,
            String text,
            float size,
            float y,
            float width) throws IOException {
        writeCentered(content, fonts, font, text, size, y, width, 0);
    }

    private void writeCentered(
            PDPageContentStream content,
            PdfFonts fonts,
            PDFont font,
            String text,
            float size,
            float y,
            float width,
            float x) throws IOException {
        String safeText = safe(text, fonts.unicode());
        float textWidth = font.getStringWidth(safeText) / 1000f * size;
        writeText(content, fonts, font, safeText, x + (width - textWidth) / 2f, y, size);
    }

    private void writeText(
            PDPageContentStream content,
            PdfFonts fonts,
            PDFont font,
            String text,
            float x,
            float y,
            float size) throws IOException {
        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(safe(text, fonts.unicode()));
        content.endText();
    }

    private void drawLine(PDPageContentStream content, float x1, float y1, float x2, float y2, Color color) throws IOException {
        content.setStrokingColor(color);
        content.moveTo(x1, y1);
        content.lineTo(x2, y2);
        content.stroke();
        content.setStrokingColor(Color.BLACK);
    }

    private List<String> wrapText(PDFont font, String text, float fontSize, float maxWidth) throws IOException {
        String normalized = valueOrDash(text);
        String[] words = normalized.split("\\s+");
        ArrayList<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            float width = font.getStringWidth(candidate) / 1000f * fontSize;
            if (width > maxWidth && !current.isEmpty()) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines.isEmpty() ? List.of("-") : lines;
    }

    private PdfFonts loadFonts(PDDocument document) throws IOException {
        Optional<PdfFonts> bundledFonts = bundledFonts(document);
        if (bundledFonts.isPresent()) {
            return bundledFonts.get();
        }

        Optional<Path> regularPath = configuredFont(REGULAR_FONT_PATH_ENV)
                .or(() -> firstExisting(REGULAR_FONT_CANDIDATES));
        Optional<Path> boldPath = configuredFont(BOLD_FONT_PATH_ENV)
                .or(() -> firstExisting(BOLD_FONT_CANDIDATES));
        if (regularPath.isPresent()) {
            PDFont regular = PDType0Font.load(document, regularPath.get().toFile());
            PDFont bold = boldPath.isPresent()
                    ? PDType0Font.load(document, boldPath.get().toFile())
                    : regular;
            log.info("Using invoice PDF fonts: regular={}, bold={}", regularPath.get(), boldPath.orElse(regularPath.get()));
            return new PdfFonts(regular, bold, true);
        }

        log.warn("No Unicode font found for invoice PDF export. Falling back to standard PDF fonts.");
        return new PdfFonts(
                new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
                false
        );
    }

    private Optional<PdfFonts> bundledFonts(PDDocument document) throws IOException {
        ClassPathResource regularResource = new ClassPathResource(BUNDLED_REGULAR_FONT);
        if (!regularResource.exists()) {
            return Optional.empty();
        }

        ClassPathResource boldResource = new ClassPathResource(BUNDLED_BOLD_FONT);
        boolean hasBoldResource = boldResource.exists();
        try (InputStream regularStream = regularResource.getInputStream()) {
            PDFont regular = PDType0Font.load(document, regularStream);
            PDFont bold = regular;
            if (hasBoldResource) {
                try (InputStream boldStream = boldResource.getInputStream()) {
                    bold = PDType0Font.load(document, boldStream);
                }
            }
            log.info("Using bundled invoice PDF fonts: regular={}, bold={}", BUNDLED_REGULAR_FONT, hasBoldResource ? BUNDLED_BOLD_FONT : BUNDLED_REGULAR_FONT);
            return Optional.of(new PdfFonts(regular, bold, true));
        }
    }

    private Optional<Path> configuredFont(String envName) {
        String configuredPath = System.getenv(envName);
        if (!StringUtils.hasText(configuredPath)) {
            return Optional.empty();
        }

        Path path = Paths.get(configuredPath.trim());
        if (Files.isRegularFile(path)) {
            return Optional.of(path);
        }

        log.warn("Configured invoice PDF font path from {} does not exist: {}", envName, configuredPath);
        return Optional.empty();
    }

    private Optional<Path> firstExisting(List<String> candidates) {
        return candidates.stream()
                .map(Paths::get)
                .filter(Files::isRegularFile)
                .findFirst();
    }

    private String productName(Order order) {
        Product product = product(order);
        return product != null ? valueOrDash(product.getName()) : valueOrDash(sku(order));
    }

    private String variantName(Order order) {
        ProductVariant variant = variant(order);
        return variant != null ? valueOrDash(variant.getVariantName()) : "-";
    }

    private String colorName(Order order) {
        ProductSku productSku = order != null ? order.getProductSku() : null;
        MasterColor color = productSku != null ? productSku.getColor() : null;
        return color != null ? valueOrDash(color.getColorName()) : "-";
    }

    private String sku(Order order) {
        ProductSku productSku = order != null ? order.getProductSku() : null;
        return productSku != null ? valueOrDash(productSku.getSku()) : "-";
    }

    private Product product(Order order) {
        ProductVariant variant = variant(order);
        return variant != null ? variant.getProduct() : null;
    }

    private ProductVariant variant(Order order) {
        ProductSku productSku = order != null ? order.getProductSku() : null;
        return productSku != null ? productSku.getVariant() : null;
    }

    private String formatDate(LocalDateTime value) {
        return value != null ? DATE_FORMATTER.format(value) : "-";
    }

    private String formatAmount(BigDecimal amount) {
        return amount != null ? currencyFormatter.format(amount) + " VND" : "-";
    }

    private String invoiceTypeLabel(InvoiceType type) {
        if (type == null) return "-";
        return switch (type) {
            case DEPOSIT -> "Đặt cọc";
            case FINAL_PAYMENT -> "Thanh toán cuối";
            case DIRECT_PURCHASE -> "Mua trực tiếp";
            case REFUND -> "Hoàn tiền";
        };
    }

    private String invoiceStatusLabel(InvoiceStatus status) {
        if (status == null) return "-";
        return switch (status) {
            case PENDING -> "Chờ thanh toán";
            case PAID -> "Đã thanh toán";
            case CANCELLED -> "Đã hủy";
        };
    }

    private String paymentMethodLabel(PaymentMethod method) {
        if (method == null) return "-";
        return switch (method) {
            case CASH -> "Tiền mặt";
            case BANK_TRANSFER -> "Chuyển khoản/VNPay";
            case CREDIT_CARD -> "Thẻ tín dụng";
        };
    }

    private String valueOrDash(String value) {
        return StringUtils.hasText(value) ? value.trim() : "-";
    }

    private String safe(String text, boolean unicode) {
        String value = valueOrDash(text).replaceAll("[\\r\\n\\t]+", " ");
        if (unicode) {
            return value;
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized)
                .replaceAll("")
                .replace('Đ', 'D')
                .replace('đ', 'd');
    }

    private record PdfFonts(PDFont regular, PDFont bold, boolean unicode) {
    }
}
