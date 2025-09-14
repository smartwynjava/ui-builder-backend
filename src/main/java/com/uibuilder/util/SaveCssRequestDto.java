package com.uibuilder.util;

import lombok.Data;

@Data
public class SaveCssRequestDto {
	private String pageId;
	private String cssString;	
}
