package dev.nelon.orderservice.api;

public record OrderItemRequestDto(
	Long itemId,
	Integer quantity,
	String name
) {
}
