package dev.nelon.orderservice.api;

import dev.nelon.commonlibs.http.payment.PaymentMethod;

public record OrderPaymentRequest(
	PaymentMethod paymentMethod
) {
}
