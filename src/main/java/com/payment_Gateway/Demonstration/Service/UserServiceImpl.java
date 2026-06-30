package com.payment_Gateway.Demonstration.Service;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payment_Gateway.Demonstration.DTO.LoginRequestDto;
import com.payment_Gateway.Demonstration.DTO.SignupRequestDto;
import com.payment_Gateway.Demonstration.Entity.User;
import com.payment_Gateway.Demonstration.Repository.UserRepository;
import com.payment_Gateway.Demonstration.Exception.InvalidPasswordException;
import com.payment_Gateway.Demonstration.Exception.UserAlreadyExistsException;
import com.payment_Gateway.Demonstration.Exception.UserNotFoundException;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	public String registerUser(SignupRequestDto signupRequestDto) {
		
		// check if email already exists in the database
		if (userRepository.existsByEmail(signupRequestDto.getEmail())) {
			 throw new UserAlreadyExistsException("User already exists with email : " + signupRequestDto.getEmail());
		}
		
		User user = User.builder()
				.fullName(signupRequestDto.getFullName())
				.email(signupRequestDto.getEmail())
				.password(signupRequestDto.getPassword())
				.build();
		
		userRepository.save(user);
		return "User registered successfully";
	}
	
	public User loginUser(LoginRequestDto loginRequestDto) {
		
		// check if user exists with the given email
		 User user = userRepository.findByEmail(loginRequestDto.getEmail()).orElseThrow(() -> new UserNotFoundException("User not found with email : " + loginRequestDto.getEmail()));
		
		if(!user.getPassword().equals(loginRequestDto.getPassword())) {
			throw new InvalidPasswordException("Invalid password for email : " + loginRequestDto.getEmail());
			
		}
		
		System.out.println("Login successful for user : " + user.getEmail());
		
		return user;
		
	}

}
