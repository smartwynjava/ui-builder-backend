package com.uibuilder.application.page.dto;

import javax.validation.constraints.NotNull;

import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
public class UpdatePageInput {
	
	@NotNull(message = "page name should not be null")
	private String name;
	@NotNull(message = "project id should not be null")
	private Integer projectId;
	private PageAndFormEnum pageOrForm;

}
