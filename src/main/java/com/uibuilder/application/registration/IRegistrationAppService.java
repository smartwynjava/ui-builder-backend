package com.uibuilder.application.registration;

import com.uibuilder.domain.model.OrganizationEntity;
import com.uibuilder.application.authorization.user.dto.CreateUserOutput;

public interface IRegistrationAppService {
	public void createAndAssignRolesAndPermissions(CreateUserOutput userDt, Long tenantId);
	public OrganizationEntity createOrganizationEntity(String name);
	public void sendVerificationEmail(String clientUrl, String emailAddress, Long userId);
}
