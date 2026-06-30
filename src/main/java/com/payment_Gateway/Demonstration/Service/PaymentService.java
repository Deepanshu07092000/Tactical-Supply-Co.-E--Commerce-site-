package com.payment_Gateway.Demonstration.Service;

import com.payment_Gateway.Demonstration.DTO.PaymentVerificationDto;
import com.payment_Gateway.Demonstration.Entity.Payment;

public interface PaymentService {
	
	// Save verified payment into database
    String savePayment(Long userId, String userEmail, PaymentVerificationDto paymentVerificationDto);
    
    // Get the latest payment details from the database 
    Payment getLatestPayment(Long userId);

}
