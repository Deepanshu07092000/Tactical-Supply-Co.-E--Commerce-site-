package com.payment_Gateway.Demonstration.Service;

import com.payment_Gateway.Demonstration.DTO.LoginRequestDto;
import com.payment_Gateway.Demonstration.DTO.SignupRequestDto;
import com.payment_Gateway.Demonstration.Entity.User;

public interface UserService {
	
	//---- Method to register a new user --//
	String registerUser(SignupRequestDto signupRequestDto);
	
	//---- Method to login a user --//
	User loginUser(LoginRequestDto loginRequestDto);
	

}
