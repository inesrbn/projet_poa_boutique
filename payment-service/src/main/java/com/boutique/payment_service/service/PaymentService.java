package com.boutique.payment_service.service;

import com.boutique.payment_service.dto.CreatePaymentRequest;
import com.boutique.payment_service.dto.PaymentResponse;
import com.boutique.payment_service.erreur.ErreurMetier;
import com.boutique.payment_service.model.Payment;
import com.boutique.payment_service.model.StatutPaiement;
import com.boutique.payment_service.repository.PaymentRepository;
import com.boutique.payment_service.strategy.MoyenPaiement;
import com.boutique.payment_service.strategy.PaiementFactory;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private static final BigDecimal LIMITE = new BigDecimal("1000.00");

    private final PaymentRepository paymentRepository;
    private final PaiementFactory paiementFactory;

    public PaymentService(PaymentRepository paymentRepository, PaiementFactory paiementFactory) {
        this.paymentRepository = paymentRepository;
        this.paiementFactory = paiementFactory;
    }

    @Transactional
    public PaymentResponse traiter(CreatePaymentRequest request) {
        MoyenPaiement strategie = paiementFactory.creer(request.moyen());
        boolean accepte = request.montant().compareTo(LIMITE) <= 0
                && strategie.autoriser(request.montant());
        StatutPaiement statut = accepte ? StatutPaiement.ACCEPTE : StatutPaiement.REFUSE;
        String message = accepte ? "Paiement accepté" : "Paiement refusé : le montant dépasse 1 000 €";

        // Accepted and refused attempts are both stored for traceability.
        Payment payment = paymentRepository.save(new Payment(request.orderId(), request.montant(),
                strategie.nom(), statut, message));
        return PaymentResponse.fromEntity(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse obtenir(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ErreurMetier(HttpStatus.NOT_FOUND, "Paiement introuvable : " + id));
        return PaymentResponse.fromEntity(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> obtenirParCommande(Long orderId) {
        return paymentRepository.findByOrderIdOrderByDatePaiementDesc(orderId).stream()
                .map(PaymentResponse::fromEntity).toList();
    }
}
