package com.uibuilder.application.page.dto;

import javax.validation.constraints.NotNull;

import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
public class PageCreationInput {
	
	@NotNull(message = "page name should not be null")
	private String name;
	
	@NotNull(message = "page Or From name should not be null")
	private PageAndFormEnum pageOrForm;
	
	@NotNull(message = "project id should not be null")
	private Integer projectId;
	
	private String pageLayout;

}
