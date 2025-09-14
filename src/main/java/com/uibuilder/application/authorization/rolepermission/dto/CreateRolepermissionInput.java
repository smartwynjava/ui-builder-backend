package com.uibuilder.application.authorization.rolepermission.dto;

import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreateRolepermissionInput {

	@NotNull(message = "permissionId Should not be null")
	private Long permissionId;

	@NotNull(message = "roleId Should not be null")
	private Long roleId;
	private Long tenantId;
}
