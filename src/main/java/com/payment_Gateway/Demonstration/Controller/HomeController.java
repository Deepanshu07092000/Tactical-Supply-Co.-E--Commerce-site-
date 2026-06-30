package com.payment_Gateway.Demonstration.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.payment_Gateway.Demonstration.Entity.Payment;
import com.payment_Gateway.Demonstration.Service.PaymentService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Gun_Armory")
public class HomeController {
	
	@Autowired
	private PaymentService paymentService;
	
	@GetMapping()
	public String showArmoryPage() {
		return "index";
	}
	
	@GetMapping("/Snipers")
    public String showSnipersPage() {
        return "Sniper"; 
    }
	
	@GetMapping("/Shotguns")
    public String showShotgunsPage() {
        return "Shotguns"; 
    }
	
	@GetMapping("/Machineguns")
    public String showMachinegunsPage() {
        return "Machineguns"; 
    }
	
	@GetMapping("/Sub-Machineguns")
    public String showSubMachinegunsPage() {
        return "SubMachinegun"; 
    }
	
	@GetMapping("/Pistols")
    public String showPistolsPage() {
        return "Pistols"; 
    }
	
	@GetMapping("/Accessories")
    public String showAccessoriesPage() {
        return "Accessories"; 
    }
	
	@GetMapping("/payment-success")
	public String showPaymentSuccessPage(HttpSession session, Model model) {

	    // ---------------------------------------------
	    // Get Logged-in User ID from Session
	    // ---------------------------------------------
	    Long userId = (Long) session.getAttribute("userId");
	    if (userId == null) {
	        System.out.println("No Active Session Found.");
	        return "redirect:/Gun_Armory";
	    }

	    // ---------------------------------------------
	    // Fetch Latest Payment From Database
	    // ---------------------------------------------
	    Payment payment = paymentService.getLatestPayment(userId);

	    if (payment == null) {
	        System.out.println("Payment Record Not Found.");
	        return "redirect:/Gun_Armory";
	    }

	    // ---------------------------------------------
	    // Send Data To Thymeleaf
	    // ---------------------------------------------
	    model.addAttribute("paymentId", payment.getRazorpayPaymentId());
	    model.addAttribute("orderId", payment.getRazorpayOrderId());
	    model.addAttribute("amount", payment.getAmount());
	    model.addAttribute("paymentDate", payment.getPaymentDate());
	    return "Payment-Success";
	}
	
	

}
