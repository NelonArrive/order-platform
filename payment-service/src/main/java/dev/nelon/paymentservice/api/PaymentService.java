package dev.nelon.paymentservice.api;

import dev.nelon.paymentservice.domain.PaymentMethod;
import dev.nelon.paymentservice.domain.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
	
	private final PaymentMapper mapper;
	private final PaymentRepository paymentRepository;
	
	public CreatePaymentResponseDto makePayment(CreatePaymentRequestDto request) {
		var found = paymentRepository.findByOrderId(request.orderId());
		if (found.isPresent()) {
			log.info("Payment already exist for orderId={}", request.orderId());
			return mapper.toResponseDto(found.get());
		}
		
		var entity = mapper.toEntity(request);
		
		var status = request.paymentMethod().equals(PaymentMethod.QR)
			? PaymentStatus.PAYMENT_FAILED
			: PaymentStatus.PAYMENT_SUCCEEDED;
		
		entity.setPaymentStatus(status);
		
		var savedEntity = paymentRepository.save(entity);
		return mapper.toResponseDto(savedEntity);
	}
	
}
