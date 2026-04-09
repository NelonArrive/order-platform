package dev.nelon.paymentservice.domain;

import dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto;
import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
import dev.nelon.commonlibs.http.payment.PaymentMethod;
import dev.nelon.commonlibs.http.payment.PaymentStatus;
import dev.nelon.paymentservice.domain.db.PaymentMapper;
import dev.nelon.paymentservice.domain.db.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
	
	private final PaymentMapper mapper;
	private final PaymentRepository repository;
	
	public CreatePaymentResponseDto makePayment(CreatePaymentRequestDto request) {
		var found = repository.findByOrderId(request.orderId());
		if (found.isPresent()) {
			log.info("Payment already exists for orderId={}", request.orderId());
			return mapper.toResponseDto(found.get());
		}
		
		var entity = mapper.toEntity(request);
		
		var status = request.paymentMethod().equals(PaymentMethod.QR)
			? PaymentStatus.PAYMENT_FAILED
			: PaymentStatus.PAYMENT_SUCCEEDED;
		
		entity.setPaymentStatus(status);
		
		var savedEntity = repository.save(entity);
		return mapper.toResponseDto(savedEntity);
	}
	
}
