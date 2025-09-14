package com.uibuilder.domain.model;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Data;
import lombok.ToString;

@Data
@Entity
@ToString
@Table(name = "variable_master")
public class VariableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "pageId", nullable = false)
	private PageEntity page;

//	private String variableName;
//	private String variableType;
//	private String variableOwner;
//	private String isList;
//	private String dataValue;
//	private String targetAction;
//	private String objectValue;
//	private LocalDateTime createdAt;
//	private LocalDateTime modifiedAt;
	
	private String variableName;
	private String variableType;
	private String variableOwner;
	private String variableScope;
	private String requestHeaders;
	private String requestParams;
	private String requestBody;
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

}
