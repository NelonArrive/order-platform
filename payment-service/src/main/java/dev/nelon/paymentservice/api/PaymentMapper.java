package dev.nelon.paymentservice.api;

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
	
	PaymentEntity toEntity(CreatePaymentRequestDto request);
	
	@Mapping(source = "id", target = "payment_id")
	CreatePaymentResponseDto toResponseDto(PaymentEntity entity);
}
