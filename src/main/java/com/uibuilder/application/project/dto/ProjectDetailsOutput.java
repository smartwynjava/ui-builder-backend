package com.uibuilder.application.project.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class ProjectDetailsOutput implements Comparable<ProjectDetailsOutput>{
	
	private Integer id;
	private String name;
	private Integer clientId;
	private String clientName;
	private String description;
	private String directoryPath;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	
	@Override
	public int compareTo(ProjectDetailsOutput projectDetailsOutput) {
		if (this.getCreatedAt() == null || projectDetailsOutput.getCreatedAt() == null)
			return 0;
		return this.getCreatedAt().compareTo(projectDetailsOutput.getCreatedAt());
	}
	
}
