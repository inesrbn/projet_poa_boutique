package com.boutique.order_service.client;

import com.boutique.order_service.dto.ProductResponse;
import com.boutique.order_service.dto.StockOperationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(RestClient.Builder builder,
                         @Value("${services.product-url}") String productUrl) {
        this.restClient = builder.baseUrl(productUrl).build();
    }

    public ProductResponse obtenir(Long productId) {
        try {
            return restClient.get().uri("/api/products/{id}", productId)
                    .retrieve().body(ProductResponse.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new ServiceExterneException(HttpStatus.NOT_FOUND, "Produit introuvable : " + productId);
            }
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service des produits a refusé la consultation.");
        } catch (RestClientException ex) {
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service des produits est indisponible.");
        }
    }

    public void reserver(Long productId, int quantite) {
        appelerStock(productId, quantite, "reserve");
    }

    public void liberer(Long productId, int quantite) {
        appelerStock(productId, quantite, "release");
    }

    private void appelerStock(Long productId, int quantite, String action) {
        try {
            restClient.post().uri("/api/products/{id}/{action}", productId, action)
                    .body(new StockOperationRequest(quantite)).retrieve().toBodilessEntity();
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            if ("reserve".equals(action) && code == 409) {
                throw new ServiceExterneException(HttpStatus.CONFLICT,
                        "Stock insuffisant pour le produit " + productId);
            }
            if (code == 404) {
                throw new ServiceExterneException(HttpStatus.NOT_FOUND, "Produit introuvable : " + productId);
            }
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Impossible de mettre à jour le stock du produit " + productId);
        } catch (RestClientException ex) {
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service des produits est indisponible.");
        }
    }
}
