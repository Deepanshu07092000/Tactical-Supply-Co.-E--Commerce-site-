package com.payment_Gateway.Demonstration.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payment_details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	 // Logged-in User ID
    private Long userId;

    // Logged-in User Email
    private String userEmail;

    // Razorpay Order ID
    private String razorpayOrderId;

    // Razorpay Payment ID
    private String razorpayPaymentId;

    // Total Amount Paid (Stored in Rupees)
    private Double amount;

    // Currency (Example: INR)
    private String currency;

    // Payment Status ( SUCCESS / FAILED)
    private String paymentStatus;

    // Payment Creation Time
    private LocalDateTime paymentDate;

    // Automatically populate paymentDate when the record is first saved
    @PrePersist
    public void setPaymentDate() {
        this.paymentDate = LocalDateTime.now();
    }
}
