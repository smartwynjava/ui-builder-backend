package com.uibuilder.application.project.dto;

import lombok.Data;

@Data
public class UpdateProjectInput {
	
	private Integer clientId;
	private String name;
	private String description;
	private String dirctoryPath;
}
