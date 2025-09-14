package com.uibuilder.application.registration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uibuilder.domain.model.OrganizationEntity;
import com.uibuilder.domain.model.TokenverificationEntity;
import com.uibuilder.domain.organization.IOrganizationManager;
import com.uibuilder.application.authorization.permission.IPermissionAppService;
import com.uibuilder.application.authorization.permission.dto.CreatePermissionInput;
import com.uibuilder.application.authorization.permission.dto.CreatePermissionOutput;
import com.uibuilder.application.authorization.role.IRoleAppService;
import com.uibuilder.application.authorization.role.dto.CreateRoleInput;
import com.uibuilder.application.authorization.role.dto.CreateRoleOutput;
import com.uibuilder.application.authorization.rolepermission.IRolepermissionAppService;
import com.uibuilder.application.authorization.rolepermission.dto.CreateRolepermissionInput;
import com.uibuilder.application.authorization.tokenverification.ITokenVerificationAppService;
import com.uibuilder.application.authorization.user.dto.CreateUserOutput;
import com.uibuilder.application.authorization.userrole.IUserroleAppService;
import com.uibuilder.application.authorization.userrole.dto.CreateUserroleInput;
import com.uibuilder.email.application.mail.IEmailService;

@Service
public class RegistrationAppService implements IRegistrationAppService {
	
    
    @Autowired
    private IPermissionAppService _permissionAppService;
    
    @Autowired
    private IRoleAppService _roleAppService;
    
    @Autowired
    private IRolepermissionAppService _rolePermissionAppService;
    
    @Autowired
    private IUserroleAppService _userRoleAppService;

    @Autowired
    private IOrganizationManager _organizationManager;
    
    @Autowired
    private IEmailService _emailService;
    
    @Autowired
    private ITokenVerificationAppService _tokenAppService;
	
	public void createAndAssignRolesAndPermissions(CreateUserOutput userDto, Long tenantId) {
		try {
			
			CreateRoleOutput adminRole = new CreateRoleOutput();
			CreateRoleOutput devRole = new CreateRoleOutput();
			String[] roleData = getResourceFileAsString("/db/data/role.csv");
			boolean isFirstEntry = true;
			for(String entryStr:roleData) {
				String[] entry = entryStr.split(",");
				CreateRoleInput role = new CreateRoleInput();
				role.setDisplayName(entry[1]);
				role.setName(entry[2]);
				role.setTenantId(tenantId);
				if(isFirstEntry) {
					adminRole = _roleAppService.create(role);
					isFirstEntry = false;
				} else {
					devRole = _roleAppService.create(role);
				}
			}
			
			String[] permissionData = getResourceFileAsString("/db/data/permission.csv");
			List<String> devPermissions = getDeveloperPermissions();
			for(String entryStr:permissionData) {
				String[] entry = entryStr.split(",");
				CreatePermissionInput permission = new CreatePermissionInput();
				permission.setDisplayName(entry[1]);
				permission.setName(entry[2]);
				permission.setTenantId(tenantId);
				CreatePermissionOutput createdPermission = _permissionAppService.create(permission);

				CreateRolepermissionInput rolePermission = new CreateRolepermissionInput();
				rolePermission.setPermissionId(createdPermission.getId());
				rolePermission.setRoleId(adminRole.getId());
				rolePermission.setTenantId(tenantId);
				_rolePermissionAppService.create(rolePermission);
				if(devPermissions.contains(createdPermission.getName())) {
					rolePermission.setRoleId(devRole.getId());
					_rolePermissionAppService.create(rolePermission);	
				}
				
			}
			
			CreateUserroleInput userRole = new CreateUserroleInput();
			userRole.setUserId(userDto.getId());
			userRole.setRoleId(adminRole.getId());
			userRole.setTenantId(tenantId);
			_userRoleAppService.create(userRole);
			
		} catch ( IOException e) {
			e.printStackTrace();
		}
	}
	
	private List<String> getDeveloperPermissions() {
		List<String> permissions = new ArrayList<String>();
		permissions.add("CREATE_APP_IN_ASSIGNED_WORKSPACE");
		permissions.add("DELETE_APP_BY_NONCREATOR");
		permissions.add("UPDATE_APP_BY_NONCREATOR");
		return permissions;
	}
	
	public OrganizationEntity createOrganizationEntity(String name) {
		OrganizationEntity organization = new OrganizationEntity();
		organization.setName(name);

		return _organizationManager.create(organization);
	}
	
	private String[] getResourceFileAsString(String fileName) throws IOException {
	    try (InputStream is = getClass().getResourceAsStream(fileName)) {
	        if (is == null) return null;
	        try (InputStreamReader isr = new InputStreamReader(is);
	        	BufferedReader reader = new BufferedReader(isr)) {
	        	String[] data = reader
	        			.lines()
	        			.collect(
	        					Collectors.joining(System.lineSeparator())
	        			)
	        			.split(System.lineSeparator());
	        	return Arrays.copyOfRange(data, 1, data.length);
	        }
	    }
	}
	
	public void sendVerificationEmail(String clientUrl, String emailAddress, Long userId) {
        TokenverificationEntity tokenEntity = _tokenAppService.generateToken("registration", userId);

        String subject = "fastCode Registration";
        String emailText =
            "Thank you for registering with fastCode. Please verify your email account by clicking this " +
            "<a href=\"" + clientUrl + "/verify-email?token=" + tokenEntity.getToken() + "\">link</a>." +
            "<br><br>" +
            "fastCode Team";

        String from = "fastCode";
        _emailService.sendEmail(_emailService.buildMimeEmail(emailAddress, subject, emailText, from ));
    }
}
