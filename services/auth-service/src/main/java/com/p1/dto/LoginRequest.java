package com.p1.dto;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
	 @NotBlank
	    @Email
	    String email;

	    @NotBlank
	    String password;

		public LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
			super();
			this.email = email;
			this.password = password;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}
	    
	    
}