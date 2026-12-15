package com.boutique.payment_service.strategy;

import com.boutique.payment_service.erreur.ErreurMetier;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class PaiementFactory {
    private final List<MoyenPaiement> moyens;

    public PaiementFactory(List<MoyenPaiement> moyens) {
        this.moyens = moyens;
    }

    public MoyenPaiement creer(String nom) {
        String choix = nom.trim().toLowerCase(Locale.ROOT);
        return moyens.stream()
                .filter(moyen -> moyen.nom().equals(choix))
                .findFirst()
                .orElseThrow(() -> new ErreurMetier(HttpStatus.BAD_REQUEST,
                        "Moyen de paiement inconnu : " + nom));
    }
}
