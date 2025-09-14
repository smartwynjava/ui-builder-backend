package com.uibuilder.application.page.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class PageDetailOutput implements Comparable<PageDetailOutput>{
	
	private Integer id;
	private String pageName;
	private Integer projectId;
	private PageAndFormEnum pageOrForm;
	private String projectName;
	private String pageLayout;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	
	@Override
	public int compareTo(PageDetailOutput pageDetailOutput) {
		if (this.getCreatedAt() == null || pageDetailOutput.getCreatedAt() == null)
			return 0;
		return this.getCreatedAt().compareTo(pageDetailOutput.getCreatedAt());
	}

}
