package com.uibuilder.application.variable.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VariableDetailsOutput {

	private Integer id;
	private Integer pageId;
	private String pageName;
	private Integer projectId;
	private String projectName;
//	private String variableName;
//	private String variableType;
//	private String variableOwner;
//	private String isList;
//	private String dataValue;
//	private String targetAction;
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
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	private String requestHeaders;
	private String requestParams;
	private String requestBody;

}
