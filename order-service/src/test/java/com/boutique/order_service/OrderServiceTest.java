package com.boutique.order_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.boutique.order_service.client.PaymentClient;
import com.boutique.order_service.client.ProductClient;
import com.boutique.order_service.client.ServiceExterneException;
import com.boutique.order_service.dto.CreateOrderRequest;
import com.boutique.order_service.dto.OrderItemRequest;
import com.boutique.order_service.dto.ProductResponse;
import com.boutique.order_service.erreur.ErreurMetier;
import com.boutique.order_service.model.Order;
import com.boutique.order_service.repository.OrderRepository;
import com.boutique.order_service.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orderRepository;
    @Mock ProductClient productClient;
    @Mock PaymentClient paymentClient;
    @InjectMocks OrderService orderService;

    @Test
    void libereLeStockQuandLePaiementEstRefuse() {
        when(productClient.obtenir(4L)).thenReturn(
                new ProductResponse(4L, "Clavier", "", new BigDecimal("1200.00"), 5, null));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new ServiceExterneException(HttpStatus.PAYMENT_REQUIRED, "Paiement refusé"))
                .when(paymentClient).payer(any(), any(BigDecimal.class), eq("carte"));

        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> orderService.creer(3L,
                new CreateOrderRequest(List.of(new OrderItemRequest(4L, 1)), "carte")));

        assertEquals(HttpStatus.PAYMENT_REQUIRED, erreur.getStatus());
        verify(productClient).reserver(4L, 1);
        verify(productClient).liberer(4L, 1);
    }

    @Test
    void annuleLaCommandeSiLeStockEstInsuffisant() {
        when(productClient.obtenir(5L)).thenReturn(
                new ProductResponse(5L, "Souris", "", new BigDecimal("20.00"), 0, null));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new ServiceExterneException(HttpStatus.CONFLICT, "Stock insuffisant"))
                .when(productClient).reserver(5L, 2);

        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> orderService.creer(3L,
                new CreateOrderRequest(List.of(new OrderItemRequest(5L, 2)), "paypal")));

        assertEquals(HttpStatus.CONFLICT, erreur.getStatus());
    }
}
