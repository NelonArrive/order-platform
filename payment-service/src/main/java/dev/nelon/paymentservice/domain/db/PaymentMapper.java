package dev.nelon.paymentservice.domain.db;

import dev.nelon.commonlibs.http.payment.CreatePaymentRequestDto;
import dev.nelon.commonlibs.http.payment.CreatePaymentResponseDto;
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
	
	@Mapping(source = "id", target = "paymentId")
	CreatePaymentResponseDto toResponseDto(PaymentEntity entity);
}