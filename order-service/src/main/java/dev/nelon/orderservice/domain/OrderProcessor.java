package dev.nelon.orderservice.domain;

import dev.nelon.commonlibs.http.order.CreateOrderRequestDto;
import dev.nelon.commonlibs.http.order.OrderStatus;
import dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto;
import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
import dev.nelon.commonlibs.http.payment.PaymentStatus;
import dev.nelon.commonlibs.kafka.DeliveryAssignedEvent;
import dev.nelon.commonlibs.kafka.OrderPaidEvent;
import dev.nelon.orderservice.api.OrderPaymentRequest;
import dev.nelon.orderservice.domain.db.OrderEntity;
import dev.nelon.orderservice.domain.db.OrderEntityMapper;
import dev.nelon.orderservice.domain.db.OrderItemEntity;
import dev.nelon.orderservice.domain.db.OrderRepository;
import dev.nelon.orderservice.external.PaymentHttpClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProcessor {
	
	private final OrderRepository orderRepository;
	private final OrderEntityMapper orderEntityMapper;
	private final PaymentHttpClient paymentHttpClient;
	private final KafkaTemplate<Long, OrderPaidEvent> kafkaTemplate;
	
	@Value("${order-paid-topic}")
	private String orderPaidTopic;
	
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
		sendOrderPaid(entity, response);
		return orderRepository.save(entity);
	}
	
	private void sendOrderPaid(OrderEntity entity, CreatePaymentResponseDto response) {
		kafkaTemplate.send(
			orderPaidTopic,
			entity.getId(),
			OrderPaidEvent.builder()
				.orderId(entity.getId())
				.amount(entity.getTotalAmount())
				.paymentMethod(response.paymentMethod())
				.build()
		).thenAccept(result -> {
			log.info("Order Paid event sent: id={}", entity.getId());
		});
	}
	
	public void processDeliveryAssigned(DeliveryAssignedEvent event) {
		var order = getById(event.orderId());
		if (!order.getOrderStatus().equals(OrderStatus.PAID)) {
			processIncorrectDeliveryState(order);
			return;
		}
		
		order.setOrderStatus(OrderStatus.DELIVERY_ASSIGNED);
		order.setCourierName(event.courierName());
		order.setEtaMinutes(event.etaMinutes());
		orderRepository.save(order);
		log.info("Order delivery assigned processed: orderId={}", order.getId());
	}
	
	private void processIncorrectDeliveryState(OrderEntity order) {
		if (order.getOrderStatus().equals(OrderStatus.DELIVERY_ASSIGNED)) {
			log.info("Order delivery already processed: orderId={}", order.getId());
		} else {
			log.error("Trying to assign delivery but order have incorrect state: state={}", order.getId());
		}
	}
	
}
