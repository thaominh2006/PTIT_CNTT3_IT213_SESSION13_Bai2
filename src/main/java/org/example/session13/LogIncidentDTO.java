package org.example.session13;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record LogIncidentDTO(
        String timestamp,
        String serviceName,
        String hubCode,
        String trackingCode,
        String maskedCustomer,
        String errorMessage
) {
    public LogIncidentDTO {
        // Validate tracking code RK-\d{4}-\d{3}
        if (trackingCode != null && !trackingCode.matches("^RK-\\d{4}-\\d{3}$")) {
            throw new IllegalArgumentException("Invalid tracking code format. Expected RK-YYYY-NNN");
        }

        // PII Data Masking cho customer
        if (maskedCustomer != null && !maskedCustomer.isEmpty()) {
            maskedCustomer = maskCustomerData(maskedCustomer);
        }
    }

    private static String maskCustomerData(String rawCustomer) {
        // Định dạng kỳ vọng: "Nguyen Van An (Phone: 0912345678)" hoặc "Nguyen Van An (0912345678)"
        Pattern pattern = Pattern.compile("^(.*?)\\s*\\((?:Phone:\\s*)?(\\d{10,11})\\)$");
        Matcher matcher = pattern.matcher(rawCustomer);

        if (matcher.find()) {
            String name = matcher.group(1).trim();
            String phone = matcher.group(2).trim();

            // Mask tên: "Nguyen Van An" -> "N*** A***"
            String[] parts = name.split("\\s+");
            String maskedName = "";
            if (parts.length >= 2) {
                maskedName = parts[0].charAt(0) + "*** " + parts[parts.length - 1].charAt(0) + "***";
            } else if (parts.length == 1) {
                maskedName = parts[0].charAt(0) + "***";
            }

            // Mask số điện thoại: "0912345678" -> "091****678"
            String maskedPhone = phone;
            if (phone.length() >= 7) {
                maskedPhone = phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
            }

            return maskedName + " (" + maskedPhone + ")";
        }

        return rawCustomer; // Trả về nguyên gốc nếu không khớp định dạng
    }
}
