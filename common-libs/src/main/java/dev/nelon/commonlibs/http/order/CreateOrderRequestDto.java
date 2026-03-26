package dev.nelon.commonlibs.http.order;

import lombok.Builder;

import java.util.Set;

public record CreateOrderRequestDto(
	Long customerId,
	String address,
	Set<dev.nelon.commonlibs.http.order.OrderItemRequestDto> items
) {
}
