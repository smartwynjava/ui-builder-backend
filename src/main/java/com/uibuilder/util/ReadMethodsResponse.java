package com.uibuilder.util;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class ReadMethodsResponse {

	private String methodName;
	private List<Map<String, String>> parameter;
	
}
