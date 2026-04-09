package dev.nelon.orderservice.api;

import dev.nelon.commonlibs.http.order.CreateOrderRequestDto;
import dev.nelon.commonlibs.http.order.OrderDto;
import dev.nelon.orderservice.domain.db.OrderEntityMapper;
import dev.nelon.orderservice.domain.OrderProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderProcessor orderProcessor;
	private final OrderEntityMapper orderEntityMapper;
	
	@PostMapping
	public OrderDto create(
		@RequestBody CreateOrderRequestDto request
	) {
		log.info("Creating order: request={}", request);
		var saved = orderProcessor.create(request);
		return orderEntityMapper.toOrderDto(saved);
	}
	
	@GetMapping("/{id}")
	public OrderDto getOne(@PathVariable Long id) {
		log.info("Retrieving order with id {}", id);
		var found = orderProcessor.getById(id);
		return orderEntityMapper.toOrderDto(found);
	}
	
	@PostMapping("/{id}/pay")
	public OrderDto payOrder(
		@PathVariable Long id,
		@RequestBody OrderPaymentRequest request
	) {
		log.info("Paying order with id={}, request={}", id, request);
		var entity = orderProcessor.processPayment(id, request);
		return orderEntityMapper.toOrderDto(entity);
	}

}
