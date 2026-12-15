package com.boutique.order_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut;

    private Long paymentId;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public Order(Long userId, BigDecimal total) {
        this.userId = userId;
        this.total = total;
        this.statut = StatutCommande.EN_ATTENTE;
        this.dateCreation = LocalDateTime.now();
    }

    public void ajouterItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    public void payer(Long paymentId) {
        this.paymentId = paymentId;
        this.statut = StatutCommande.PAYEE;
    }

    public void annuler() { this.statut = StatutCommande.ANNULEE; }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public BigDecimal getTotal() { return total; }
    public StatutCommande getStatut() { return statut; }
    public Long getPaymentId() { return paymentId; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public List<OrderItem> getItems() { return items; }
}
