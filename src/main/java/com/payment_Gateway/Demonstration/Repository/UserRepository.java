package com.payment_Gateway.Demonstration.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payment_Gateway.Demonstration.Entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	
	//---- Optional that find user by email, return empty if not found--//
	Optional<User> findByEmail(String email);
	
	//---- Check if email already exists in the database--//
	boolean existsByEmail(String email);
	
	

}
