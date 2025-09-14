package com.uibuilder.application.page.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class PageCreationOutput {
	
	private Integer id;
	private String name;
	private Integer projectId;
//	private Integer projectName;
	
	private PageAndFormEnum pageOrForm;
	private String pageLayout;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;

}
