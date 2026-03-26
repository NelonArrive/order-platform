package dev.nelon.paymentservice.domain.db;

import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
import dev.nelon.paymentservice.domain.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
	unmappedTargetPolicy = ReportingPolicy.IGNORE,
	componentModel = MappingConstants.ComponentModel.SPRING
)
public interface PaymentMapper {
	
	PaymentEntity toEntity(dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto request);
	
	@Mapping(source = "id", target = "payment_id")
	CreatePaymentResponseDto toResponseDto(PaymentEntity entity);
}
