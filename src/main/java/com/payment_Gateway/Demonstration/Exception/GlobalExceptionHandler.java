package com.payment_Gateway.Demonstration.Exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

@ControllerAdvice
public class GlobalExceptionHandler {
	
	
	// ==========================================
    // 1. EXISTING WEB-PAGE VIEW ERROR HANDLERS
    // ==========================================
	
	@ExceptionHandler(UserAlreadyExistsException.class)
    public String handleUserAlreadyExistsException(UserAlreadyExistsException ex ,Model model) {

        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFoundException(UserNotFoundException ex, Model model) {

        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public String handleInvalidPasswordException(InvalidPasswordException ex, Model model) {

        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
    
    // ==========================================
    // 2. NEW JAVASCRIPT / REST API ERROR HANDLERS
    // ==========================================
    
    
    // Catches any validation guard clause failures from your service layer
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)   // Sends a clear HTTP 400 Bad Request status code
    public String handleIllegalArgumentException(IllegalArgumentException ex) {
        System.out.println(" [API VALIDATION ERROR]: " + ex.getMessage());
        return "INVALID_INPUT_DATA";          // Directly caught by your JS .then() or .catch() block
    }
    
    // Catches when a user tries to delete an item that is already gone
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.NOT_FOUND) // Sends a clear HTTP 404 Not Found status code
    public String handleProductNotFoundException(ProductNotFoundException ex) {
        System.out.println(" [API CRATE ERROR]: " + ex.getMessage());
        return "ITEM_NOT_FOUND_IN_CRATE";
    }
    
	// ==========================================
	// 2.5. SILENCE CHROMIUM INTERNAL DEVTOOLS & FAVICON PINGS
	// ==========================================
	@ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
	@ResponseBody
	public String handleNoResourceFoundException(org.springframework.web.servlet.resource.NoResourceFoundException ex,
			jakarta.servlet.http.HttpServletRequest request) {
		String uri = request.getRequestURI();

		// Quietly ignore both Chrome DevTools and automatic browser favicon requests
		if (uri != null && (uri.contains("com.chrome.devtools.json") || uri.contains("favicon.ico"))) {
			return ""; 
		}

		// For any other legitimate missing files (like a broken image or script path)
		System.out.println("⚠️ [STATIC RESOURCE MISSING]: " + uri);
		return "RESOURCE_NOT_FOUND";
	}
    
    
    
    // ==========================================
    // 3. ULTIMATE SAFETY NET (FALLBACK)
    // ==========================================
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        System.out.println("🚨 [CRITICAL WEB ERROR]: " + ex.getMessage());
        ex.printStackTrace();			 // Ensures you see the exact line failure inside your Spring Boot console
        
        model.addAttribute("errorMessage", "Something went wrong. Please try again.");
        return "error";
    }

}
