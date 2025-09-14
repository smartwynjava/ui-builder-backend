package com.uibuilder.application.client.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class UpdateClientOutput {
	
	private Integer clientID;
	private String name;
	private String email;
	private String country;
	private String status;

}
