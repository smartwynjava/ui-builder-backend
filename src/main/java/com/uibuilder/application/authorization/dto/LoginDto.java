package com.uibuilder.application.authorization.dto;

import java.io.Serializable;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;

import lombok.Data;

@Data
public class LoginDto implements Serializable{

	private static final long serialVersionUID = 2210918553408862766L;
	
	@NotEmpty(message = "email can not be empty")
	@Email(message = "Please enter a valid email")
	private String email;

	@NotEmpty(message = "password can not be empty")
	private String password;
	
}
