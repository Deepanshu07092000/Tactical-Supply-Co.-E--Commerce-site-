package com.payment_Gateway.Demonstration.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartRequestDto {
	
	private String productId;
	private String productName;
	private Double price;

}
