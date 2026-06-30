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
public class PaymentVerificationDto {
	
	// Razorpay Payment ID
    private String razorpayPaymentId;

    // Razorpay Order ID
    private String razorpayOrderId;

    // Razorpay Generated Signature
    private String razorpaySignature;

}
