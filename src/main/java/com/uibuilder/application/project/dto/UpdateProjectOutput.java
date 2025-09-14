package com.uibuilder.application.project.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class UpdateProjectOutput {
	
	private Integer id;
	private String name;
	private Integer clientId;
	private String description;
	private String directoryPath;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	

}
