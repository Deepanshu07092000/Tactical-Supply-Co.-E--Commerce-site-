package com.payment_Gateway.Demonstration.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payment_Gateway.Demonstration.DTO.CartRequestDto;
import com.payment_Gateway.Demonstration.DTO.CartSummaryDto;
import com.payment_Gateway.Demonstration.Entity.CartItem;
import com.payment_Gateway.Demonstration.Exception.ProductNotFoundException;
import com.payment_Gateway.Demonstration.Repository.CartRepository;

import jakarta.transaction.Transactional;

@Service
public class CartServiceImpl implements CartService {
	
	@Autowired
	private CartRepository cartRepository;
	
	//---- Method to add a product to the cart --//
	public void addToCart(Long userId, String userEmail, CartRequestDto cartRequestDto) {
	    
	    // 1. Guard Clauses: Catch bad request data before executing query pools
	    if (userId == null) {
	        throw new IllegalArgumentException("Session validation failure: User ID cannot be null.");
	    }
	    if (cartRequestDto == null) {
	        throw new IllegalArgumentException("Payload validation failure: Request body data is completely empty.");
	    }
	    if (cartRequestDto.getProductId() == null || cartRequestDto.getProductId().isBlank()) {
	        throw new IllegalArgumentException("Payload validation failure: Product ID is missing.");
	    }

	    // 2. Check whether the product already exists in user's cart
	    CartItem existingItem = cartRepository.findByUserIdAndProductId(userId, cartRequestDto.getProductId());
	    
	    if (existingItem != null) {
	    	
	        // If Exists Update unit counts for a matching record
	        existingItem.setQuantity(existingItem.getQuantity() + 1);
	        cartRepository.save(existingItem);
	        System.out.println("Quantity Updated For Product : " + existingItem.getProductName());
	    } 
	    else {
	        // If the product does not exist, create a new CartItem
	        CartItem newItem = CartItem.builder()
	                .userId(userId)
	                .userEmail(userEmail)
	                .productId(cartRequestDto.getProductId())
	                .productName(cartRequestDto.getProductName())
	                .price(cartRequestDto.getPrice())
	                .quantity(1)
	                .build();
	        
	        cartRepository.save(newItem);
	        System.out.println("New Weapon added To Tactical Crate : " + cartRequestDto.getProductName());
	    }
	}

	
	//--- Method to fetch all cart items for a user ---//
	public List<CartItem> getCartItems(Long userId) {
	    
	    // 1. Guard Clause: Catch missing parameters immediately
	    if (userId == null) {
	        throw new IllegalArgumentException("Fetch operation failed: User ID cannot be null.");
	    }
	    
	    // 2. Direct Business Logic execution without hiding errors
	    List<CartItem> cartItems = cartRepository.findByUserId(userId);
	    
	    System.out.println("Fetched " + cartItems.size() + " cart items for user id: " + userId);
	    return cartItems;
	}


	//--- Method to remove a specific item from the cart ---//
	@Transactional
	public void removeFromCart(Long userId, String productId) {
	    
	    // 1. Guard Clauses: Catch invalid data variations early
	    if (userId == null) {
	        throw new IllegalArgumentException("Removal operation failed: User ID cannot be null.");
	    }
	    if (productId == null || productId.isBlank()) {
	        throw new IllegalArgumentException("Removal operation failed: Product ID cannot be empty.");
	    }

	    // 2. Fetch the existing record to verify presence before execution
	    CartItem existingItem = cartRepository.findByUserIdAndProductId(userId, productId);
	    if (existingItem == null) {
	        throw new ProductNotFoundException("Target asset not found inside your tactical crate.");
	    }

	    // 3. Direct execution of database removal
	    cartRepository.deleteByUserIdAndProductId(userId, productId);
	    System.out.println("Product Removed From Cart : " + productId);
	}
	
	//--- Method to clear all items from the cart ---//
	@Transactional
	public void clearCart(Long userId) {

	    // 1. Guard Clause: Block invalid or null parameters early
	    if (userId == null) {
	        throw new IllegalArgumentException("Clear operation failed: User ID cannot be null.");
	    }

	    // 2. Direct execution of database removal
	    cartRepository.deleteByUserId(userId);
	    System.out.println("Cart Cleared Successfully For User : " + userId);
	}
	
	//--- Method to calculate the grandTotal of the cart-----//
	public CartSummaryDto getCartSummary(Long userId) {

	    // 1. Guard Clause: Block execution immediately if user ID is missing
	    if (userId == null) {
	        throw new IllegalArgumentException("Summary operation failed: User ID cannot be null.");
	    }

	    // 2. Calculating the grandTotal--------//
	    List<CartItem> cartItems = cartRepository.findByUserId(userId);
	    double grandTotal = 0.0;

	    for (CartItem item : cartItems) {
	        double subtotal = item.getPrice() * item.getQuantity();
	        item.setSubtotal(subtotal);
	        grandTotal += subtotal;
	    }

	    System.out.println("Cart Summary Generated For User : " + userId);
	    System.out.println("Grand Total : ₹" + grandTotal);
	    
	    // 3. Return your custom built summary DTO
	    return CartSummaryDto.builder()
	            .cartItems(cartItems)
	            .grandTotal(grandTotal)
	            .build();
	}
	


}
