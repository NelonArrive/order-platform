package dev.nelon.orderservice.domain;

import dev.nelon.commonlibs.http.order.CreateOrderRequestDto;
import dev.nelon.orderservice.domain.db.OrderEntity;
import dev.nelon.orderservice.domain.db.OrderEntityMapper;
import dev.nelon.orderservice.domain.db.OrderItemEntity;
import dev.nelon.orderservice.domain.db.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor
@Service
public class OrderProcessor {
	
	private final OrderRepository orderRepository;
	private final OrderEntityMapper orderEntityMapper;
	
	public OrderEntity create(CreateOrderRequestDto request) {
		var entity = orderEntityMapper.toEntity(request);
		calculatePricingForOrder(entity);
		entity.setOrderStatus(dev.nelon.commonlibs.http.order.OrderStatus.PENDING_PAYMENT);
		return orderRepository.save(entity);
	}
	
	public OrderEntity getById(Long id) {
		var orderEntityOptional = orderRepository.findById(id);
		return orderEntityOptional.orElseThrow(() ->
			new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found"));
	}
	
	private void calculatePricingForOrder(OrderEntity entity) {
		BigDecimal totalPrice = BigDecimal.ZERO;
		for (OrderItemEntity item : entity.getItems()) {
			var randomPrice = ThreadLocalRandom.current().nextDouble(100, 5000);
			item.setPriceAtPurchase(BigDecimal.valueOf(randomPrice));
			
			totalPrice = item.getPriceAtPurchase()
						.multiply(BigDecimal.valueOf(item.getQuantity()))
						.add(totalPrice);
		}
		entity.setTotalAmount(totalPrice);
	}
	
// process
}
