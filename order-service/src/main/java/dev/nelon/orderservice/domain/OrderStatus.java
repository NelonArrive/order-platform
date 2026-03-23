package dev.nelon.orderservice.domain;

public enum OrderStatus {
	PENDING_PAYMENT,
	PAID,
	PENDING_FAILED,
	PENDING_DELIVERY,
	DELIVERED
}
