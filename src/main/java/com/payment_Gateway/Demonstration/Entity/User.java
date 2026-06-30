package com.payment_Gateway.Demonstration.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "Full Name is required")
	@Column(name = "full_name", nullable = false)
	private String fullName;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	@Column(name = "email", nullable = false, unique = true)
	private String email;
	
	@NotBlank(message = "Password is required")
	@Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,20}$", 
			 message = "Password must contain uppercase, lowercase, number and be 8-20 characters long")
	@Column(name = "password", nullable = false)
	private String password;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	
	//---- @PrePersist is a JPA LifeCycle Callback annotation. Execute this method automatically just before inserting the record into the database--//
	@PrePersist
    public void setCreatedAt() {
        this.createdAt = LocalDateTime.now();
    }
}
