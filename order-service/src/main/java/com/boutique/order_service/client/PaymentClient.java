package com.boutique.order_service.client;

import com.boutique.order_service.dto.PaymentRequest;
import com.boutique.order_service.dto.PaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class PaymentClient {
    private final RestClient restClient;

    public PaymentClient(RestClient.Builder builder,
                         @Value("${services.payment-url}") String paymentUrl) {
        this.restClient = builder.baseUrl(paymentUrl).build();
    }

    public PaymentResponse payer(Long orderId, java.math.BigDecimal montant, String moyen) {
        try {
            return restClient.post().uri("/api/payments")
                    .body(new PaymentRequest(orderId, montant, moyen))
                    .retrieve().body(PaymentResponse.class);
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            if (code == 402) {
                throw new ServiceExterneException(HttpStatus.PAYMENT_REQUIRED,
                        "Paiement refusé (montant supérieur à 1 000 € ou moyen refusé).");
            }
            if (code == 400) {
                throw new ServiceExterneException(HttpStatus.BAD_REQUEST, "Moyen de paiement invalide.");
            }
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service de paiement ne peut pas traiter la demande.");
        } catch (RestClientException ex) {
            throw new ServiceExterneException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service de paiement est indisponible.");
        }
    }
}
