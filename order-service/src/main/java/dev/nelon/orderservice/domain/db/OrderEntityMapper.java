package dev.nelon.orderservice.domain.db;

import dev.nelon.commonlibs.http.order.CreateOrderRequestDto;
import dev.nelon.commonlibs.http.order.OrderDto;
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
