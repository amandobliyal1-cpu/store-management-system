package com.store.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Local-only card OTP simulator. It never contacts a bank or moves money. */
@Service
public class DemoPaymentService {
    public record Intent(String reference, String method, BigDecimal amount, String otp, boolean confirmed) {}
    private final Map<String, Intent> intents = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public Intent start(String method, BigDecimal amount) {
        if (!"CARD".equals(method)) {
            throw new IllegalArgumentException("Only demo card payments can be started.");
        }
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Payment amount must be positive.");
        String reference = "DEMO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String otp = "CARD".equals(method) ? String.format("%06d", random.nextInt(1_000_000)) : null;
        Intent intent = new Intent(reference, method, amount.setScale(2, java.math.RoundingMode.HALF_UP), otp, false);
        intents.put(reference, intent);
        return intent;
    }

    public Intent confirm(String reference, String otp) {
        Intent intent = intents.get(reference);
        if (intent == null) throw new IllegalArgumentException("Demo payment session not found or expired. Start again.");
        if ("CARD".equals(intent.method()) && (otp == null || !otp.equals(intent.otp())))
            throw new IllegalArgumentException("Invalid demo card OTP.");
        Intent confirmed = new Intent(intent.reference(), intent.method(), intent.amount(), intent.otp(), true);
        intents.put(reference, confirmed);
        return confirmed;
    }

    public void consume(String reference, String method, BigDecimal actualAmount) {
        if ("CASH".equals(method)) {
            if (reference != null && !reference.isBlank()) throw new IllegalArgumentException("Cash sale must not include a payment reference.");
            return;
        }
        Intent intent = intents.get(reference);
        if (intent == null || !intent.confirmed()) throw new IllegalArgumentException("Please complete demo payment verification before checkout.");
        if (!intent.method().equals(method)) throw new IllegalArgumentException("Payment method does not match the verified payment.");
        if (intent.amount().compareTo(actualAmount.setScale(2, java.math.RoundingMode.HALF_UP)) != 0)
            throw new IllegalArgumentException("Verified payment amount does not match the sale total. Start payment again.");
        intents.remove(reference);
    }
}
