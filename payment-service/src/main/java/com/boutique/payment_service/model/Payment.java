package com.boutique.payment_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 30)
    private String moyen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutPaiement statut;

    @Column(nullable = false)
    private LocalDateTime datePaiement;

    @Column(length = 255)
    private String message;

    public Payment() {
    }

    public Payment(Long orderId, BigDecimal montant, String moyen, StatutPaiement statut, String message) {
        this.orderId = orderId;
        this.montant = montant;
        this.moyen = moyen;
        this.statut = statut;
        this.message = message;
        this.datePaiement = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public BigDecimal getMontant() { return montant; }
    public String getMoyen() { return moyen; }
    public StatutPaiement getStatut() { return statut; }
    public LocalDateTime getDatePaiement() { return datePaiement; }
    public String getMessage() { return message; }
}
