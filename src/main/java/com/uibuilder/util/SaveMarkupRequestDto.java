package com.uibuilder.util;

import lombok.Data;

@Data
public class SaveMarkupRequestDto {
	private String pageId;
	private String markupString;	
}
