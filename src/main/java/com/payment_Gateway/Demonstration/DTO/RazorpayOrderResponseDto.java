package com.payment_Gateway.Demonstration.DTO;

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
public class RazorpayOrderResponseDto {
	
	// Razorpay Order ID
    private String orderId;

    // Amount in Paisa
    private Long amount;

    // Currency (INR)
    private String currency;

    // Razorpay Public Key
    private String keyId;

    // Order Status
    private String status;
    
    private String message;

}
