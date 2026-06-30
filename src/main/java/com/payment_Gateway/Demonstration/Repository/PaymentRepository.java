package com.payment_Gateway.Demonstration.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment_Gateway.Demonstration.Entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
	
	//----- Fetch the latest payment of the logged-in user
    Optional<Payment> findTopByUserIdOrderByPaymentDateDesc(Long userId);

}
