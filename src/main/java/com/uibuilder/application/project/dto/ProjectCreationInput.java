package com.uibuilder.application.project.dto;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ProjectCreationInput {
	
	@NotNull(message = "name should not be null")
	private String name;
	@NotNull(message = "client id should not be null")
	private Integer clientID;
	
	@NotNull(message = "description should not be null")
	private String description;
	
	@NotNull(message = "directory path should not be null")
	private String directoryPath;

}
