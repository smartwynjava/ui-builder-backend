package com.uibuilder.application.page.dto;

import java.time.LocalDateTime;

import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
public class UpdatePageOutput {
	
	private Integer id;
	private String pageName;
	private Integer projectId;
	private PageAndFormEnum pageOrForm;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;

}
