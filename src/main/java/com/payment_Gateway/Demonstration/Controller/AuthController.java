package com.payment_Gateway.Demonstration.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.payment_Gateway.Demonstration.DTO.LoginRequestDto;
import com.payment_Gateway.Demonstration.DTO.SignupRequestDto;
import com.payment_Gateway.Demonstration.Entity.User;
import com.payment_Gateway.Demonstration.Service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
	
	@Autowired
	private UserService userService;
	
	@PostMapping("/Gun_Armory/signup")
	@ResponseBody 					// Return raw text responses directly to JavaScript
	public String registerUser(SignupRequestDto signupRequestDto) {
		try {
			String response = userService.registerUser(signupRequestDto);
			System.out.println(response); 		// Keeps your console tracking intact
			
			// Checks what your Service Layer returned to match console descriptions
			if (response != null && response.contains("already exists")) {
				return "USER_EXISTS";
			}
			return "SUCCESS";
			
		} catch (Exception ex) {
			System.out.println(ex.getMessage());
			if (ex.getMessage() != null && ex.getMessage().contains("already exists")) {
				return "USER_EXISTS";
			}
			return "ERROR: " + ex.getMessage();
		}
	}
	
	@PostMapping("/Gun_Armory/login")
	@ResponseBody 						// Return raw text responses directly to JavaScript
	public String loginUser(LoginRequestDto loginRequestDto,HttpSession session) {

	    try {

	        User user = userService.loginUser(loginRequestDto);

	        // Create Session
	        session.setAttribute("userId", user.getId());
	        session.setAttribute("email", user.getEmail());
	        session.setAttribute("fullName", user.getFullName());

	        System.out.println("Authenticated User : " + user.getEmail());
	        System.out.println("Session Created For User : " + user.getEmail());

	        return "SUCCESS";

	    } catch (Exception ex) {

	        System.out.println(ex.getMessage());

	        String msg = ex.getMessage().toLowerCase();

	        // Match exceptions to simple flags for JavaScript
	        if (msg.contains("password")) {
	            return "INVALID_PASSWORD";
	        }
	        else if (msg.contains("user not found")) {
	            return "USER_NOT_FOUND";
	        }

	        return "INVALID_CREDENTIALS";
	    }
	}
	
	
	//------ To logout the user and invalidate the session ------//
	@PostMapping("/Gun_Armory/logout")
	@ResponseBody
	public String logoutUser(HttpSession session) {

	    String email = (String) session.getAttribute("email");

	    session.invalidate();

	    System.out.println("Session Destroyed For User : " + email);

	    return "LOGOUT_SUCCESS";
	}

}
