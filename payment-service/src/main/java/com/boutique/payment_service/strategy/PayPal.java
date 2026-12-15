package com.boutique.payment_service.strategy;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PayPal implements MoyenPaiement {
    @Override
    public String nom() { return "paypal"; }

    @Override
    public boolean autoriser(BigDecimal montant) {
        // The payment is simulated: the amount limit is checked by the service.
        return true;
    }
}
