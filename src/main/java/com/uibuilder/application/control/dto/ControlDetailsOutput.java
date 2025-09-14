package com.uibuilder.application.control.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ControlDetailsOutput {

	private Integer id;
	private String controlDescription;
	private Integer pageId;
	private String pageName;
	private Integer projectId;
	private String projectName;
	private String script;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;

}
