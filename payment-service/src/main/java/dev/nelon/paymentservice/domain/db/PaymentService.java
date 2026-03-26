package dev.nelon.paymentservice.domain.db;

import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
import dev.nelon.commonlibs.http.payment.PaymentMethod;
import dev.nelon.commonlibs.http.payment.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
	
	private final PaymentMapper mapper;
	private final PaymentRepository paymentRepository;
	
	public CreatePaymentResponseDto makePayment(dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto request) {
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
