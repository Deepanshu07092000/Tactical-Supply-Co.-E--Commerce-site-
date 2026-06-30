package com.payment_Gateway.Demonstration.Payment;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payment_Gateway.Demonstration.DTO.CartSummaryDto;
import com.payment_Gateway.Demonstration.DTO.PaymentVerificationDto;
import com.payment_Gateway.Demonstration.DTO.RazorpayOrderResponseDto;
import com.payment_Gateway.Demonstration.Service.CartService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import com.razorpay.RazorpayException;

@Service
public class RazorpayServiceImpl implements RazorpayService{

	 @Autowired
	    private RazorpayClient razorpayClient;

	    @Autowired
	    private CartService cartService;

	    @Autowired
	    private RazorpayConfig razorpayConfig;

	    @Override
	    public RazorpayOrderResponseDto createOrder(Long userId) {

	        try {
	            //------- Validate User
	            if (userId == null) {
	                throw new RuntimeException("User Session Expired.");
	            }

	            System.out.println("=================================================");
	            System.out.println("Creating Razorpay Order For User : " + userId);

	            
	            //----- Fetch Cart Summary
	            CartSummaryDto cartSummary = cartService.getCartSummary(userId);

	            if (cartSummary == null || cartSummary.getCartItems() == null || cartSummary.getCartItems().isEmpty()) {
	                throw new RuntimeException("Cart is Empty.");
	            }

	            
	            //------ Fetch Grand Total
	            Double grandTotal = cartSummary.getGrandTotal();

	            //------- Convert Rupees to Paisa
	            //------- Razorpay accepts amount only in Paisa

	            Long amountInPaisa = Math.round(grandTotal * 100);
	            System.out.println("Amount In Paisa : " + amountInPaisa);

	           
	            //-------- Prepare Razorpay Order Request
	            JSONObject orderRequest = new JSONObject();

	            orderRequest.put("amount", amountInPaisa);
	            orderRequest.put("currency", "INR");
	            orderRequest.put("receipt", "ORDER_" + System.currentTimeMillis());

	            // Optional
	            orderRequest.put("payment_capture", 1);

	           
	            //--------- Call Razorpay Server
	            Order razorpayOrder = razorpayClient.orders.create(orderRequest);

	            System.out.println("Razorpay Order Created Successfully");

	           
	            //---------- Prepare Response DTO
	            RazorpayOrderResponseDto response = RazorpayOrderResponseDto.builder()
	                            .orderId(razorpayOrder.get("id"))
	                            .amount(Long.valueOf(
	                                    razorpayOrder.get("amount").toString()))
	                            .currency(razorpayOrder.get("currency"))
	                            .status(razorpayOrder.get("status"))
	                            .keyId(razorpayConfig.getKeyId())
	                            .message("Razorpay Order Created Successfully")
	                            .build();

	            System.out.println("Order Id : " + response.getOrderId());
	            System.out.println("=================================================");

	            return response;

	        } catch (Exception ex) {

	            System.out.println("=================================================");
	            System.out.println("Razorpay Order Creation Failed");
	            System.out.println(ex.getMessage());
	            System.out.println("=================================================");

	            return RazorpayOrderResponseDto.builder()
	                    .status("FAILED")
	                    .message(ex.getMessage())
	                    .build();
	        }
	    }

	    @Override
	    public String verifyPayment(PaymentVerificationDto paymentVerificationDto) {

	        try {
	            System.out.println("Verifying Razorpay Payment...");
	            System.out.println("=========================================");

	       
	            //-----  Prepare verification payload

	            JSONObject paymentDetails = new JSONObject();
	            paymentDetails.put("razorpay_order_id",paymentVerificationDto.getRazorpayOrderId());
	            paymentDetails.put("razorpay_payment_id",paymentVerificationDto.getRazorpayPaymentId());
	            paymentDetails.put("razorpay_signature",paymentVerificationDto.getRazorpaySignature());

	           
	            //----------  Verify Signature 
	            boolean isPaymentValid = Utils.verifyPaymentSignature(paymentDetails,razorpayConfig.getKeySecret());

	            if (isPaymentValid) {
	                System.out.println("Payment Signature Verified Successfully.");
	                return "PAYMENT_VERIFIED";
	            }

	            System.out.println("Payment Signature Verification Failed.");
	            return "PAYMENT_VERIFICATION_FAILED";

	        }
	        catch (RazorpayException ex) {

	            System.out.println("Razorpay Verification Error : " + ex.getMessage());
	            return "PAYMENT_VERIFICATION_FAILED";
	        }
	        catch (Exception ex) {

	            System.out.println("Unexpected Error : " + ex.getMessage());
	            return "PAYMENT_VERIFICATION_FAILED";
	        }
	    }
		

}
