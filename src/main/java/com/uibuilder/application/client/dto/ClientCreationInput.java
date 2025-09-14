package com.uibuilder.application.client.dto;

import lombok.Data;

@Data
public class ClientCreationInput {
	
	private String name;
	private String email;
	private String password;
	private String country;
	private String status;

}
