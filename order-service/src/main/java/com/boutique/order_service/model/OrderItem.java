package com.boutique.order_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, length = 150)
    private String nomProduit;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false)
    private Integer quantite;

    public OrderItem() {
    }

    public OrderItem(Long productId, String nomProduit, BigDecimal prixUnitaire, Integer quantite) {
        this.productId = productId;
        this.nomProduit = nomProduit;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
    }

    public void setOrder(Order order) { this.order = order; }
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getNomProduit() { return nomProduit; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public Integer getQuantite() { return quantite; }
    public BigDecimal getSousTotal() { return prixUnitaire.multiply(BigDecimal.valueOf(quantite)); }
}
