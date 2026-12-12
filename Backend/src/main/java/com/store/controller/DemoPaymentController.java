package com.store.controller;

import com.store.service.DemoPaymentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments/demo")
@PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
public class DemoPaymentController {
    private final DemoPaymentService payments;
    public DemoPaymentController(DemoPaymentService payments) { this.payments = payments; }

    @PostMapping("/start")
    public Map<String, Object> start(@RequestBody Map<String, Object> body) {
        String method = String.valueOf(body.getOrDefault("method", ""));
        BigDecimal amount = new BigDecimal(String.valueOf(body.get("amount")));
        var intent = payments.start(method, amount);
        return Map.of("reference", intent.reference(), "method", intent.method(), "amount", intent.amount(), "demoOtp", intent.otp() == null ? "" : intent.otp(), "message", "Simulation only. No money is collected.");
    }

    @PostMapping("/confirm")
    public Map<String, Object> confirm(@RequestBody Map<String, String> body) {
        var intent = payments.confirm(body.get("reference"), body.get("otp"));
        return Map.of("confirmed", true, "reference", intent.reference(), "message", "Demo payment verified. No real transaction occurred.");
    }
}
