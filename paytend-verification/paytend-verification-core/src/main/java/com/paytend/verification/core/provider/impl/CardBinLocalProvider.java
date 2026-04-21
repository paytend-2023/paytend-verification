package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class CardBinLocalProvider implements VerificationProvider<String, Map<String, Object>> {

    @Override
    public String providerName() {
        return "local_card_bin_rules";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String digits = input.replaceAll("\\s+", "");
        String cardBin = digits.length() >= 8 ? digits.substring(0, 8) : digits;
        boolean formatValid = digits.matches("^\\d{6,19}$");
        String scheme = formatValid ? detectScheme(cardBin) : "UNKNOWN";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("card_bin", cardBin);
        payload.put("card_scheme", scheme);
        payload.put("card_type", "UNKNOWN");
        payload.put("card_funding", "UNKNOWN");
        payload.put("issuer_name", "UNKNOWN");
        payload.put("country_code", "UNKNOWN");
        payload.put("format_valid", formatValid);
        payload.put("luhn_valid", formatValid && luhnValid(digits));
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(formatValid)
            .sources(List.of(providerName()))
            .build();
    }

    private String detectScheme(String digits) {
        if (!digits.matches("^\\d+$")) {
            return "UNKNOWN";
        }
        if (digits.startsWith("4")) {
            return "VISA";
        }
        if (digits.length() >= 2) {
            int prefix2 = Integer.parseInt(digits.substring(0, 2));
            if (prefix2 >= 51 && prefix2 <= 55) {
                return "MASTERCARD";
            }
        }
        if (digits.length() >= 4) {
            int prefix4 = Integer.parseInt(digits.substring(0, 4));
            if (prefix4 >= 2221 && prefix4 <= 2720) {
                return "MASTERCARD";
            }
        }
        if (digits.startsWith("34") || digits.startsWith("37")) {
            return "AMEX";
        }
        return "UNKNOWN";
    }

    private boolean luhnValid(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = cardNumber.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }
}
