package com.payment_Gateway.Demonstration.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment_Gateway.Demonstration.Entity.CartItem;

public interface CartRepository extends JpaRepository<CartItem, Long> {
	
	// 1. Fetch all items currently stored in a single user's tactical crate
	List<CartItem> findByUserId(Long userId);
	
	// 2. Remove a specific item from a user's tactical crate based on the product ID
	void deleteByUserIdAndProductId(Long userId, String productId);
	
	// 3. Clear all items from a user's tactical crate
	void deleteByUserId(Long userId);
	
	// 4. Check if a specific weapon configuration already exists in the user's cart
	CartItem findByUserIdAndProductId(Long userId, String productId);

}
