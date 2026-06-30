package com.payment_Gateway.Demonstration.Payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.razorpay.RazorpayClient;

import lombok.Getter;

@Getter
@Configuration
public class RazorpayConfig {
	
	// Read Razorpay Key ID from application.properties
    @Value("${razorpay.key.id}")
    private String keyId;
    
    // Read Razorpay Key Secret from application.properties
    @Value("${razorpay.key.secret}")
    private String keySecret;

    // Create a single RazorpayClient Bean
    @Bean
    public RazorpayClient razorpayClient() throws Exception {

        System.out.println("=========================================");
        System.out.println("Initializing Razorpay Client...");
        System.out.println("Key ID Loaded Successfully : " + keyId);
        System.out.println("=========================================");

        return new RazorpayClient(keyId, keySecret);
    }

}
