package dev.nelon.orderservice.domain;

import dev.nelon.orderservice.api.CreateOrderRequestDto;
import dev.nelon.orderservice.api.OrderDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
	unmappedTargetPolicy = ReportingPolicy.IGNORE,
	componentModel = MappingConstants.ComponentModel.SPRING
)
public interface OrderEntityMapper {
	
	OrderEntity toEntity(CreateOrderRequestDto request);
	
	OrderDto toOrderDto(OrderEntity orderEntity);
}
