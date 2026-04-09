package dev.nelon.commonlibs.kafka;

import dev.nelon.commonlibs.http.payment.PaymentMethod;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderPaidEvent(
	Long orderId,
	PaymentMethod paymentMethod,
	BigDecimal amount
) {
}
