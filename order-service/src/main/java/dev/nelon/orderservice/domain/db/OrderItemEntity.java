package dev.nelon.orderservice.domain.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "order_item")
public class OrderItemEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private OrderEntity order;
	
	@Column(name = "item_id")
	private Long itemId;
	
	@Column(name = "quantity")
	private Integer quantity;
	
	@Column(name = "item_name")
	private String name;
	
	@Column(name = "price_at_purchace")
	private BigDecimal priceAtPurchase;
	
	
}
