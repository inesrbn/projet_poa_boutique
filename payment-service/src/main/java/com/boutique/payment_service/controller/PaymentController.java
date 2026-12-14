package com.boutique.payment_service.controller;

import com.boutique.payment_service.dto.CreatePaymentRequest;
import com.boutique.payment_service.dto.PaymentResponse;
import com.boutique.payment_service.model.StatutPaiement;
import com.boutique.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "ok"); }

    @PostMapping("/api/payments")
    public ResponseEntity<PaymentResponse> creer(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse payment = paymentService.traiter(request);
        if (payment.statut() == StatutPaiement.REFUSE) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(payment);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    @GetMapping("/api/payments/{id}")
    public PaymentResponse obtenir(@PathVariable Long id) {
        return paymentService.obtenir(id);
    }

    @GetMapping("/api/payments/order/{orderId}")
    public List<PaymentResponse> obtenirParCommande(@PathVariable Long orderId) {
        return paymentService.obtenirParCommande(orderId);
    }
}
