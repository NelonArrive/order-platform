package dev.nelon.paymentservice.api;

import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
import dev.nelon.paymentservice.domain.db.PaymentService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@AllArgsConstructor
public class PaymentController {
	
	private final PaymentService paymentService;
	
	@PostMapping
	public CreatePaymentResponseDto createPayment(
		@RequestBody dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto request
	) {
		log.info("Received request: paymentRequest={}", request);
		return paymentService.makePayment(request);
	}
}
