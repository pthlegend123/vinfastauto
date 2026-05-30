package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.configs.VnpayConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.VnpayRefundResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class VnpayService {
    private static final DateTimeFormatter VNPAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public String createOrderUrl(long totalAmount, String orderId, String ipAddress) throws UnsupportedEncodingException {
        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String orderType = "other";
        long amount = totalAmount * 100; // Tiền nhân 100 theo chuẩn VNPAY

        String vnp_TxnRef = orderId;
        String vnp_TmnCode = VnpayConfig.vnp_TmnCode;

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", "Thanh toán đơn hàng: " + vnp_TxnRef);
        vnp_Params.put("vnp_OrderType", orderType);
        vnp_Params.put("vnp_Locale", "vn"); // Mặc định tiếng Việt
        vnp_Params.put("vnp_ReturnUrl", VnpayConfig.vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", ipAddress);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        vnp_Params.put("vnp_CreateDate", formatter.format(cld.getTime()));

        cld.add(Calendar.MINUTE, 15);
        vnp_Params.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        // Sắp xếp và tạo Hash bảo mật
        List fieldNames = new ArrayList(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                hashData.append(fieldName).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                query.append(URLEncoder.encode(fieldName, StandardCharsets.UTF_8.toString())).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }

        String queryUrl = query.toString();
        String vnp_SecureHash = VnpayConfig.hmacSHA512(VnpayConfig.secretKey, hashData.toString());
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;

        // TRẢ VỀ ĐƯỜNG DẪN DẠNG STRING
        return VnpayConfig.vnp_PayUrl + "?" + queryUrl;
    }

    public String createInternalPaymentUrl(
            long totalAmount,
            String txnRef,
            String orderInfo,
            String ipAddress) throws UnsupportedEncodingException {
        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String orderType = "other";
        long amount = totalAmount * 100;

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", VnpayConfig.vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", txnRef);
        vnp_Params.put("vnp_OrderInfo", StringUtils.hasText(orderInfo) ? orderInfo : "Thanh toán hóa đơn: " + txnRef);
        vnp_Params.put("vnp_OrderType", orderType);
        vnp_Params.put("vnp_Locale", "vn");
        vnp_Params.put("vnp_ReturnUrl", VnpayConfig.vnp_InternalReturnUrl);
        vnp_Params.put("vnp_IpAddr", ipAddress);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        vnp_Params.put("vnp_CreateDate", formatter.format(cld.getTime()));

        cld.add(Calendar.MINUTE, 15);
        vnp_Params.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        List fieldNames = new ArrayList(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                hashData.append(fieldName).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                query.append(URLEncoder.encode(fieldName, StandardCharsets.UTF_8.toString())).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }

        String queryUrl = query.toString();
        String vnp_SecureHash = VnpayConfig.hmacSHA512(VnpayConfig.secretKey, hashData.toString());
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        return VnpayConfig.vnp_PayUrl + "?" + queryUrl;
    }

    public VnpayRefundResponse refundTransaction(
            String orderCode,
            BigDecimal amount,
            String originalTransactionNo,
            LocalDateTime originalTransactionDate,
            String createBy,
            String ipAddress,
            String transactionType,
            String reason) throws IOException {
        String vnpRequestId = VnpayConfig.getRandomNumber(8);
        String vnpVersion = "2.1.0";
        String vnpCommand = "refund";
        String vnpTmnCode = VnpayConfig.vnp_TmnCode;
        String vnpTransactionType = StringUtils.hasText(transactionType) ? transactionType : "02";
        String vnpTxnRef = orderCode;
        String vnpAmount = amount
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.UNNECESSARY)
                .toPlainString();
        String vnpOrderInfo = StringUtils.hasText(reason)
                ? reason
                : "Hoàn tiền GD OrderId:" + vnpTxnRef;
        String vnpTransactionNo = StringUtils.hasText(originalTransactionNo) ? originalTransactionNo : "";
        String vnpTransactionDate = originalTransactionDate.format(VNPAY_DATE_FORMATTER);
        String vnpCreateBy = StringUtils.hasText(createBy) ? createBy : "system";

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnpCreateDate = formatter.format(cld.getTime());
        String vnpIpAddr = StringUtils.hasText(ipAddress) ? ipAddress : "127.0.0.1";

        JsonObject vnpParams = new JsonObject();
        vnpParams.addProperty("vnp_RequestId", vnpRequestId);
        vnpParams.addProperty("vnp_Version", vnpVersion);
        vnpParams.addProperty("vnp_Command", vnpCommand);
        vnpParams.addProperty("vnp_TmnCode", vnpTmnCode);
        vnpParams.addProperty("vnp_TransactionType", vnpTransactionType);
        vnpParams.addProperty("vnp_TxnRef", vnpTxnRef);
        vnpParams.addProperty("vnp_Amount", vnpAmount);
        vnpParams.addProperty("vnp_OrderInfo", vnpOrderInfo);
        if (StringUtils.hasText(vnpTransactionNo)) {
            vnpParams.addProperty("vnp_TransactionNo", vnpTransactionNo);
        }
        vnpParams.addProperty("vnp_TransactionDate", vnpTransactionDate);
        vnpParams.addProperty("vnp_CreateBy", vnpCreateBy);
        vnpParams.addProperty("vnp_CreateDate", vnpCreateDate);
        vnpParams.addProperty("vnp_IpAddr", vnpIpAddr);

        String hashData = String.join("|",
                vnpRequestId,
                vnpVersion,
                vnpCommand,
                vnpTmnCode,
                vnpTransactionType,
                vnpTxnRef,
                vnpAmount,
                vnpTransactionNo,
                vnpTransactionDate,
                vnpCreateBy,
                vnpCreateDate,
                vnpIpAddr,
                vnpOrderInfo);
        String vnpSecureHash = VnpayConfig.hmacSHA512(VnpayConfig.secretKey, hashData);
        vnpParams.addProperty("vnp_SecureHash", vnpSecureHash);

        JsonObject jsonResponse = postJson(VnpayConfig.vnp_ApiUrl, vnpParams);
        Map<String, String> rawResponse = toStringMap(jsonResponse);

        return VnpayRefundResponse.builder()
                .vnpRequestId(rawResponse.getOrDefault("vnp_RequestId", vnpRequestId))
                .vnpResponseCode(rawResponse.get("vnp_ResponseCode"))
                .vnpMessage(rawResponse.get("vnp_Message"))
                .vnpTxnRef(rawResponse.getOrDefault("vnp_TxnRef", vnpTxnRef))
                .vnpTransactionNo(rawResponse.get("vnp_TransactionNo"))
                .vnpAmount(rawResponse.getOrDefault("vnp_Amount", vnpAmount))
                .vnpTransactionStatus(rawResponse.get("vnp_TransactionStatus"))
                .rawResponse(rawResponse)
                .build();
    }

    public boolean isValidSignature(HttpServletRequest request) {
        Map<String, String> fields = new HashMap<>();
        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements(); ) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);
            if ((fieldName != null) && (fieldName.length() > 0)) {
                fields.put(fieldName, fieldValue);
            }
        }

        String vnp_SecureHash_VNPAY = fields.remove("vnp_SecureHash");
        if (fields.containsKey("vnp_SecureHashType")) {
            fields.remove("vnp_SecureHashType");
        }

        List<String> fieldNames = new ArrayList<>(fields.keySet());
        Collections.sort(fieldNames);

        // 4. Mã hóa URL và nối chuỗi (Logic y hệt như ajaxServlet.java)
        StringBuilder hashData = new StringBuilder();
        try {
            Iterator<String> itr = fieldNames.iterator();
            while (itr.hasNext()) {
                String fieldName = itr.next();
                String fieldValue = fields.get(fieldName);
                if ((fieldValue != null) && (fieldValue.length() > 0)) {
                    hashData.append(fieldName);
                    hashData.append('=');
                    // Phải encode URL y hệt lúc tạo đơn
                    hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                    if (itr.hasNext()) {
                        hashData.append('&');
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // 5. Dùng secretKey hệ thống để băm chuỗi vừa tạo
        String mySecureHash = VnpayConfig.hmacSHA512(VnpayConfig.secretKey, hashData.toString());

        // 6. Trả về kết quả so sánh
        return mySecureHash.equals(vnp_SecureHash_VNPAY);
    }

    private JsonObject postJson(String urlString, JsonObject payload) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(20_000);
        connection.setDoOutput(true);

        byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(body);
        }

        InputStream stream = connection.getResponseCode() >= 400
                ? connection.getErrorStream()
                : connection.getInputStream();
        if (stream == null) {
            throw new IOException("Empty response from VNPay refund API");
        }
        String responseBody = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        return JsonParser.parseString(responseBody).getAsJsonObject();
    }

    private Map<String, String> toStringMap(JsonObject jsonObject) {
        Map<String, String> values = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            JsonElement value = entry.getValue();
            values.put(entry.getKey(), value == null || value.isJsonNull() ? null : value.getAsString());
        }
        return values;
    }
}
