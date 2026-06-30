package com.payment_Gateway.Demonstration.Payment;

import com.payment_Gateway.Demonstration.DTO.PaymentVerificationDto;
import com.payment_Gateway.Demonstration.DTO.RazorpayOrderResponseDto;

public interface RazorpayService {
	
	// Creates a Razorpay Order for the logged-in user
    RazorpayOrderResponseDto createOrder(Long userId);
    
    // ---- Verify Razorpay Payment Signature ---- //
    String verifyPayment(PaymentVerificationDto paymentVerificationDto);

}
