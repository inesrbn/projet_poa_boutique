package com.boutique.payment_service.repository;

import com.boutique.payment_service.model.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderIdOrderByDatePaiementDesc(Long orderId);
}
