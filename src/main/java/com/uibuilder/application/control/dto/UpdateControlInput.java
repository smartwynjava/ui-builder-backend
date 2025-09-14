package com.uibuilder.application.control.dto;

import lombok.Data;

@Data
public class UpdateControlInput {
	
	private String controlDescription;
	private Integer pageId;
	private Integer projectId;

}
