package com.payment_Gateway.Demonstration.Controller;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.payment_Gateway.Demonstration.DTO.CartRequestDto;
import com.payment_Gateway.Demonstration.DTO.CartSummaryDto;
import com.payment_Gateway.Demonstration.DTO.PaymentVerificationDto;
import com.payment_Gateway.Demonstration.DTO.RazorpayOrderResponseDto;
import com.payment_Gateway.Demonstration.Entity.CartItem;
import com.payment_Gateway.Demonstration.Payment.RazorpayService;
import com.payment_Gateway.Demonstration.Service.CartService;
import com.payment_Gateway.Demonstration.Service.PaymentService;

import jakarta.servlet.http.HttpSession;

@RestController
public class CartController {
	
	 @Autowired
     private CartService cartService;
	 
	 @Autowired
	 private RazorpayService razorpayService;
	 
	 @Autowired
	 private PaymentService paymentService;

	 @PostMapping("/Gun_Armory/add-to-cart")
	 public String addToCart(@RequestBody CartRequestDto cartRequestDto, HttpSession session) {
	     
	     Long userId = (Long) session.getAttribute("userId");
	     String userEmail = (String) session.getAttribute("email");

	     // --- Check if user is logged in(Validate session) ---//
	     if (userId == null || userEmail == null) {
	         return "USER_NOT_LOGGED_IN";
	     }

	     // --- Call the service layer to add the product to the cart ---//
	     cartService.addToCart(userId, userEmail, cartRequestDto);
	     return "PRODUCT_ADDED";
	 }
	
	
	 @GetMapping("/Gun_Armory/cart")
	 @ResponseBody
	 public List<CartItem> viewCart(HttpSession session) {

	     Long userId = (Long) session.getAttribute("userId");
	     
	     // --- Check if user is logged in(Validate session) ---//
	     if (userId == null) {
	         System.out.println("View Cart Intercepted: No Active Session Found.");
	         return Collections.emptyList();
	     }
	     
	     // --- Call the service layer to fetch cart items for the user ---//
	     List<CartItem> cartItems = cartService.getCartItems(userId);
	     
	     System.out.println("Cart Retrieved Successfully For User : " + userId);
	     return cartItems;
	 }
	
	
	 @DeleteMapping("/Gun_Armory/remove-from-cart/{productId}")
	 @ResponseBody
	 public String removeFromCart(@PathVariable String productId, HttpSession session) {

	     Long userId = (Long) session.getAttribute("userId");
	     
	     // --- Check if user is logged in(Validate session) ---//
	     if (userId == null) {
	         System.out.println("Remove Operation Failed: No Active Session.");
	         return "LOGIN_REQUIRED";
	     }
	     
	     // --- Call the service layer to remove the product from the cart ---//
	     cartService.removeFromCart(userId, productId);
	     return "PRODUCT_REMOVED";
	 }
	
	 @DeleteMapping("/Gun_Armory/clear-cart")
	 @ResponseBody
	 public String clearCart(HttpSession session) {

	     Long userId = (Long) session.getAttribute("userId");

	     // --- Check if user is logged in(Validate session) ---//
	     if (userId == null) {
	         System.out.println("Clear Cart Operation Aborted: No Active Session.");
	         return "LOGIN_REQUIRED";
	     }

	     // --- Call the service layer to remove all the product from the cart ---//
	     cartService.clearCart(userId);
	     
	     System.out.println("Cart Cleared Successfully For User : " + userId);
	     return "CART_CLEARED";
	 }
	
	
	 @GetMapping("/Gun_Armory/cart-summary")
	 @ResponseBody
	 public CartSummaryDto getCartSummary(HttpSession session) {

	     Long userId = (Long) session.getAttribute("userId");

	     // --- Check if user is logged in(Validate session) ---//
	     if (userId == null) {
	         System.out.println("Cart Summary Aborted: No Active Session Found.");
	         return CartSummaryDto.builder()
	                 .cartItems(Collections.emptyList())
	                 .grandTotal(0.0)
	                 .build();
	     }

	     // --- Call the service layer to calculate the grandTotal of the products ---//
	     CartSummaryDto cartSummary = cartService.getCartSummary(userId);

	     System.out.println("Cart Summary Retrieved Successfully For User: " + userId);
	     return cartSummary;
	 }
	 
	 
	
	//---------  Create Razorpay Order
	@PostMapping("/Gun_Armory/create-order")
	@ResponseBody
	public RazorpayOrderResponseDto createOrder(HttpSession session) {

	    try {
	    	
	    	// --- Check if user is logged in(Validate session) ---//
	        Long userId = (Long) session.getAttribute("userId");

	        if (userId == null) {
	            System.out.println("Create Order Failed : User Not Logged In.");
	            return RazorpayOrderResponseDto.builder()
	                    .status("FAILED")
	                    .message("Please login first.")
	                    .build();
	        }

	        //------  Call Razorpay Service
	        RazorpayOrderResponseDto response = razorpayService.createOrder(userId);
	        return response;

	    } catch (Exception ex) {

	        System.out.println("Create Order Controller Error : " + ex.getMessage());

	        return RazorpayOrderResponseDto.builder()
	                .status("FAILED")
	                .message(ex.getMessage())
	                .build();
	    }
	}
	
	
	
	//--------  Verify Razorpay Payment
	@PostMapping("/Gun_Armory/verify-payment")
	@ResponseBody
	public String verifyPayment(@RequestBody PaymentVerificationDto paymentVerificationDto,
	                            HttpSession session) {

	    try {

	    	// --- Check if user is logged in(Validate session) ---//
	        Long userId = (Long) session.getAttribute("userId");

	        if (userId == null) {
	            System.out.println("Payment Verification Failed : User Not Logged In.");
	            return "LOGIN_REQUIRED";
	        }

	       
	        //------- Print Payment Details
	        System.out.println("=========================================");
	        System.out.println("Payment Verification Request Received");
	        System.out.println("User ID    : " + userId);
	        System.out.println("Payment ID : " + paymentVerificationDto.getRazorpayPaymentId());
	        System.out.println("Order ID   : " + paymentVerificationDto.getRazorpayOrderId());
	        System.out.println("Signature  : " + paymentVerificationDto.getRazorpaySignature());
	        System.out.println("=========================================");

	        //----- Call Razorpay Service(Verify Razorpay Signature)
	     
	     String paymentStatus = razorpayService.verifyPayment(paymentVerificationDto);
	     System.out.println("Payment Verification Result : " + paymentStatus);
	 
	     //---------  Continue only if payment is verified
			if ("PAYMENT_VERIFIED".equals(paymentStatus)) {
				String userEmail = (String) session.getAttribute("email");
				
				//------  Save Payment Details
				String paymentSaveStatus = paymentService.savePayment(userId, userEmail, paymentVerificationDto);
				System.out.println("Payment Save Result : " + paymentSaveStatus);

				//------- Clear Cart only if payment is saved successfully

				if ("PAYMENT_SAVED".equals(paymentSaveStatus)) {
					cartService.clearCart(userId);
					System.out.println("Cart Cleared Successfully.");
					return "PAYMENT_COMPLETED";
				}
				return paymentSaveStatus;
			}
			return paymentStatus;

		}
	    catch (Exception ex) {
	        System.out.println("Payment Verification Error : " + ex.getMessage());
	        return "PAYMENT_FAILED";
	    }

	}


}
