package com.uibuilder.application.client.dto;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class UpdateClientInput {
	
	@NotNull(message = "name should not be null")
	private String name;
	@NotNull(message = "email should not be null")
	private String email;
	private String country;
	private String status;

}
