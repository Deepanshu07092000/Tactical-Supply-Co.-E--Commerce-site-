package com.payment_Gateway.Demonstration.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequestDto {
	
	@NotBlank(message = "Full Name is required")
	private String fullName;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	private String email;
	
	@NotBlank(message = "Password is required")
	@Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,20}$", 
			 message = "Password must contain uppercase, lowercase, number and be 8-20 characters long")
	private String password;
	
}
