package dev.nelon.commonlibs.http.payment;

import java.math.BigDecimal;

public record CreatePaymentResponseDto(
	Long paymentId,
	Long orderId,
	PaymentMethod paymentMethod,
	PaymentStatus paymentStatus,
	BigDecimal amount
) {
}
