package com.uibuilder.application.variable.dto;

import lombok.Data;

@Data
public class UpdateVariableInput {
	
//	private String variableName;
//	private String variableType;
//	private String variableOwner;
//	private String isList;
//	private String dataValue;
//	private String targetAction;
//	private Integer pageId;
//	private Integer projectId;
//	private String objectValue;
	
	private String variableName;
	private String variableType;
	private String variableOwner;
	private String variableScope;
	private String isList;
	private String dataValue;
	private String targetAction;
	private String objectValue;
	private String apiURL;
	private String apiMethod;
	private String methodName;
	private String parameters;
	private String serviceKeyValue;
	private String serviceName;
	private Integer pageId;
	private Integer projectId;
	private String requestHeaders;
	private String requestParams;
	private String requestBody;

}
