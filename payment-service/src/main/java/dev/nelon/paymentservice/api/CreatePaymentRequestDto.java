package dev.nelon.paymentservice.api;

import dev.nelon.paymentservice.domain.PaymentMethod;

import java.math.BigDecimal;

public record CreatePaymentRequestDto(
	Long orderId,
	PaymentMethod paymentMethod,
	BigDecimal amount
) {
}
