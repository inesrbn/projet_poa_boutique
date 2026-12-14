package com.boutique.payment_service.dto;

import com.boutique.payment_service.model.Payment;
import com.boutique.payment_service.model.StatutPaiement;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long orderId,
        BigDecimal montant,
        String moyen,
        StatutPaiement statut,
        LocalDateTime datePaiement,
        String message
) {
    public static PaymentResponse fromEntity(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getOrderId(), payment.getMontant(),
                payment.getMoyen(), payment.getStatut(), payment.getDatePaiement(), payment.getMessage());
    }
}
