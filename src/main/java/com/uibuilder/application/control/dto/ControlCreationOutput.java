package com.uibuilder.application.control.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class ControlCreationOutput {
	
	private Integer id;
	private String controlDescription;
	private Integer pageId;
	private Integer projectId;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;

}
