package com.payment_Gateway.Demonstration.DTO;

import java.util.List;

import com.payment_Gateway.Demonstration.Entity.CartItem;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartSummaryDto {
	
	private List<CartItem> cartItems;
	private Double grandTotal;

}
