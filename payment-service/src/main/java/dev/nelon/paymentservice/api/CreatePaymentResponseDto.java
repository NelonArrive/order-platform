package dev.nelon.paymentservice.api;

import dev.nelon.paymentservice.domain.PaymentMethod;
import dev.nelon.paymentservice.domain.PaymentStatus;

import java.math.BigDecimal;

public record CreatePaymentResponseDto(
	Long paymentId,
	Long orderId,
	PaymentMethod paymentMethod,
	PaymentStatus paymentStatus,
	BigDecimal amount
) {
}
