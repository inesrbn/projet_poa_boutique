package com.boutique.payment_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.boutique.payment_service.dto.CreatePaymentRequest;
import com.boutique.payment_service.dto.PaymentResponse;
import com.boutique.payment_service.model.Payment;
import com.boutique.payment_service.model.StatutPaiement;
import com.boutique.payment_service.repository.PaymentRepository;
import com.boutique.payment_service.service.PaymentService;
import com.boutique.payment_service.strategy.MoyenPaiement;
import com.boutique.payment_service.strategy.PaiementFactory;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock PaymentRepository paymentRepository;
    @Mock PaiementFactory paiementFactory;
    @Mock MoyenPaiement moyenPaiement;
    @InjectMocks PaymentService paymentService;

    @Test
    void refuseEtEnregistreUnMontantSuperieurA1000() {
        when(paiementFactory.creer("carte")).thenReturn(moyenPaiement);
        when(moyenPaiement.nom()).thenReturn("carte");
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse resultat = paymentService.traiter(
                new CreatePaymentRequest(7L, new BigDecimal("1000.01"), "carte"));

        assertEquals(StatutPaiement.REFUSE, resultat.statut());
        assertEquals("1000.01", resultat.montant().toPlainString());
    }

    @Test
    void accepteUnMontantInferieurOuEgalALimite() {
        when(paiementFactory.creer("paypal")).thenReturn(moyenPaiement);
        when(moyenPaiement.nom()).thenReturn("paypal");
        when(moyenPaiement.autoriser(any())).thenReturn(true);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse resultat = paymentService.traiter(
                new CreatePaymentRequest(8L, new BigDecimal("1000.00"), "paypal"));

        assertEquals(StatutPaiement.ACCEPTE, resultat.statut());
    }
}
