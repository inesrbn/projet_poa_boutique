package com.boutique.order_service.service;

import com.boutique.order_service.client.PaymentClient;
import com.boutique.order_service.client.ProductClient;
import com.boutique.order_service.client.ServiceExterneException;
import com.boutique.order_service.dto.CreateOrderRequest;
import com.boutique.order_service.dto.OrderItemRequest;
import com.boutique.order_service.dto.OrderResponse;
import com.boutique.order_service.dto.PaymentResponse;
import com.boutique.order_service.dto.ProductResponse;
import com.boutique.order_service.erreur.ErreurMetier;
import com.boutique.order_service.model.Order;
import com.boutique.order_service.model.OrderItem;
import com.boutique.order_service.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository orderRepository, ProductClient productClient, PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.paymentClient = paymentClient;
    }

    public OrderResponse creer(Long userId, CreateOrderRequest request) {
        Map<Long, Integer> quantites = regrouperArticles(request.items());
        List<ProductResponse> produits = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        // Prices are read from the product service, never trusted from the browser.
        for (Map.Entry<Long, Integer> ligne : quantites.entrySet()) {
            ProductResponse produit;
            try {
                produit = productClient.obtenir(ligne.getKey());
            } catch (ServiceExterneException ex) {
                throw new ErreurMetier(ex.getStatus(), ex.getMessage());
            }
            produits.add(produit);
            total = total.add(produit.prix().multiply(BigDecimal.valueOf(ligne.getValue())));
        }

        Order order = new Order(userId, total);
        for (int i = 0; i < produits.size(); i++) {
            ProductResponse produit = produits.get(i);
            int quantite = quantites.get(produit.id());
            order.ajouterItem(new OrderItem(produit.id(), produit.nom(), produit.prix(), quantite));
        }
        order = orderRepository.save(order);

        List<Map.Entry<Long, Integer>> reserves = new ArrayList<>();
        try {
            for (Map.Entry<Long, Integer> ligne : quantites.entrySet()) {
                productClient.reserver(ligne.getKey(), ligne.getValue());
                reserves.add(Map.entry(ligne.getKey(), ligne.getValue()));
            }
        } catch (ServiceExterneException ex) {
            libererReservations(reserves);
            order.annuler();
            orderRepository.save(order);
            throw new ErreurMetier(ex.getStatus(), ex.getMessage());
        }

        try {
            PaymentResponse paiement = paymentClient.payer(order.getId(), total, request.moyen());
            order.payer(paiement == null ? null : paiement.id());
            return OrderResponse.fromEntity(orderRepository.save(order));
        } catch (ServiceExterneException ex) {
            libererReservations(reserves);
            order.annuler();
            orderRepository.save(order);
            throw new ErreurMetier(ex.getStatus(), ex.getMessage());
        }
    }

    public List<OrderResponse> lister(Long userId) {
        return orderRepository.findByUserIdOrderByDateCreationDesc(userId).stream()
                .map(OrderResponse::fromEntity).toList();
    }

    public OrderResponse obtenir(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ErreurMetier(HttpStatus.NOT_FOUND, "Commande introuvable : " + orderId));
        return OrderResponse.fromEntity(order);
    }

    private Map<Long, Integer> regrouperArticles(List<OrderItemRequest> items) {
        Map<Long, Integer> resultat = new LinkedHashMap<>();
        for (OrderItemRequest item : items) {
            resultat.merge(item.productId(), item.quantite(), Integer::sum);
        }
        return resultat;
    }

    private void libererReservations(List<Map.Entry<Long, Integer>> reserves) {
        // A failed release must not hide the original order or payment error.
        for (Map.Entry<Long, Integer> ligne : reserves) {
            try {
                productClient.liberer(ligne.getKey(), ligne.getValue());
            } catch (ServiceExterneException ignored) {
                // A later reconciliation can handle a product service outage.
            }
        }
    }
}
