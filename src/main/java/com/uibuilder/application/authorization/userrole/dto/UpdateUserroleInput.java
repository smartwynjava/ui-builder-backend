package com.uibuilder.application.authorization.userrole.dto;

import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateUserroleInput {

	@NotNull(message = "roleId Should not be null")
	private Long roleId;

	@NotNull(message = "user Id Should not be null")
	private Long userId;

	private Long version;
	private Long tenantId;

}
