package com.boutique.payment_service.strategy;

import java.math.BigDecimal;

public interface MoyenPaiement {
    String nom();
    boolean autoriser(BigDecimal montant);
}
