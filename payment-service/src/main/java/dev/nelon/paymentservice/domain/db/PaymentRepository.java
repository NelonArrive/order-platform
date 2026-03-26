package dev.nelon.paymentservice.domain.db;

import dev.nelon.paymentservice.domain.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
	Optional<PaymentEntity> findByOrderId(Long orderId);
}
