package dev.nelon.orderservice.domain;

import dev.nelon.commonlibs.http.order.CreateOrderRequestDto;
import dev.nelon.commonlibs.http.order.OrderStatus;
import dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto;
import dev.nelon.commonlibs.http.payment.PaymentStatus;
import dev.nelon.orderservice.api.OrderPaymentRequest;
import dev.nelon.orderservice.domain.db.OrderEntity;
import dev.nelon.orderservice.domain.db.OrderEntityMapper;
import dev.nelon.orderservice.domain.db.OrderItemEntity;
import dev.nelon.orderservice.domain.db.OrderRepository;
import dev.nelon.orderservice.external.PaymentHttpClient;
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
	private final PaymentHttpClient paymentHttpClient;
	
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
	
	public OrderEntity processPayment(Long id, OrderPaymentRequest request) {
		var entity = getById(id);
		if (!entity.getOrderStatus().equals(OrderStatus.PENDING_PAYMENT)) {
			throw new RuntimeException("Order must be in status PENDING_PAYMENT");
		}
		var response = paymentHttpClient.createPayment(CreatePaymentRequestDto.builder()
				.orderId(id)
				.paymentMethod(request.paymentMethod())
				.amount(entity.getTotalAmount())
			.build());
		
		if (response.paymentStatus().equals(PaymentStatus.PAYMENT_SUCCEEDED)) {
			entity.setOrderStatus(OrderStatus.PENDING_FAILED);
		} else {
			entity.setOrderStatus(OrderStatus.PAID);
		}
		return orderRepository.save(entity);
	}
}
