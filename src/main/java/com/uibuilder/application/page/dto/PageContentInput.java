package com.uibuilder.application.page.dto;

import lombok.Data;

@Data
public class PageContentInput {
	
	private Integer pageId;
	private String htmlContent;
	private String cssContent;
	private String TypeScriptContent;

}
