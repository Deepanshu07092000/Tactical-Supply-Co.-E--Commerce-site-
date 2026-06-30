package com.payment_Gateway.Demonstration.Service;

import java.util.List;

import com.payment_Gateway.Demonstration.DTO.CartRequestDto;
import com.payment_Gateway.Demonstration.DTO.CartSummaryDto;
import com.payment_Gateway.Demonstration.Entity.CartItem;

public interface CartService {
	
	//---- Method to add a product to the cart --//
	void addToCart(Long userId, String userEmail, CartRequestDto cartRequestDto);
	
	//--- Method to fetch all cart items for a user ---//
	List<CartItem> getCartItems(Long userId);
	
	//--- Method to remove a specific item from the cart ---//
	void removeFromCart(Long userId, String productId);
	
	//--- Method to clear all items from the cart ---//
	void clearCart(Long userId);
	
	//--- Method to calculate grandTotal of the cart---//
	CartSummaryDto getCartSummary(Long userId);

}
