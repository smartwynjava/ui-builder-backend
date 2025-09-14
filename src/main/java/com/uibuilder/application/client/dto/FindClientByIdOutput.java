package com.uibuilder.application.client.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class FindClientByIdOutput {

	private Integer clientId;
	private String emailAddress;
	private String name;
	private String country;
	private String status;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	

}
