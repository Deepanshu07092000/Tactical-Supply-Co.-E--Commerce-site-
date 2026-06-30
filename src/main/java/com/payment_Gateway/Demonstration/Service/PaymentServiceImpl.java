package com.payment_Gateway.Demonstration.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payment_Gateway.Demonstration.DTO.CartSummaryDto;
import com.payment_Gateway.Demonstration.DTO.PaymentVerificationDto;
import com.payment_Gateway.Demonstration.Entity.Payment;
import com.payment_Gateway.Demonstration.Repository.PaymentRepository;

@Service
public class PaymentServiceImpl implements PaymentService{
	
	@Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private CartService cartService;

    @Override
    public String savePayment(Long userId,String userEmail,PaymentVerificationDto paymentVerificationDto) {

        try {
            System.out.println("Saving Payment Details...");
            System.out.println("=========================================");

            //-----  Fetch Cart Summary
            CartSummaryDto cartSummary = cartService.getCartSummary(userId);

            if (cartSummary == null) {
                throw new RuntimeException("Cart Summary Not Found.");
            }
            
            //------  Create Payment Entity
            Payment payment = Payment.builder()
                    .userId(userId)
                    .userEmail(userEmail)
                    .razorpayOrderId(paymentVerificationDto.getRazorpayOrderId())
                    .razorpayPaymentId(paymentVerificationDto.getRazorpayPaymentId())
                    .amount(cartSummary.getGrandTotal())
                    .currency("INR")
                    .paymentStatus("SUCCESS")
                    .build();

            
            //------ Save Payment
            paymentRepository.save(payment);

            System.out.println("Payment Saved Successfully.");
            System.out.println("Payment Id : " + payment.getRazorpayPaymentId());
            System.out.println("=========================================");
            return "PAYMENT_SAVED";

        }
        catch (Exception ex) {

            System.out.println("=========================================");
            System.out.println("Payment Saving Failed");
            System.out.println(ex.getMessage());
            System.out.println("=========================================");

            return "PAYMENT_SAVE_FAILED";
        }
    }

    @Override
    public Payment getLatestPayment(Long userId) {

        try {
            System.out.println("Fetching Latest Payment...");
            System.out.println("User ID : " + userId);

            Payment payment = paymentRepository.findTopByUserIdOrderByPaymentDateDesc(userId).orElseThrow(() ->
                            new RuntimeException("No Payment Record Found."));

            System.out.println("Latest Payment Retrieved Successfully.");
            System.out.println("Payment ID : " + payment.getRazorpayPaymentId());
            System.out.println("=========================================");

            return payment;

        } catch (Exception ex) {
            System.out.println("Failed To Fetch Latest Payment");
            System.out.println(ex.getMessage());
            System.out.println("=========================================");
            return null;
        }
    }

}
