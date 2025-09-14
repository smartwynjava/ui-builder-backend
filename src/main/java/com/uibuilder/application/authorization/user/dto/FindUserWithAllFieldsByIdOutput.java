package com.uibuilder.application.authorization.user.dto;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FindUserWithAllFieldsByIdOutput {

    private Long id;
    private String githubUsername;
    private String gitlabUsername;
    private int accessFailedCount;
    private String emailAddress;
    private Boolean isEmailConfirmed;
    private Boolean isLockoutEnabled;
    private Boolean isPhoneNumberConfirmed;
    private Date lastLoginTime;
    private Date lockoutEndDateUtc;
    private String firstName;
    private String phoneNumber;
    private Long profilePictureId;
    private Boolean isActive;
    private Boolean shouldChangePasswordOnNextLogin;
    private String password;
    private String lastName;
    private String userName;
    private String authenticationSource;
    private Long tenantId;
//    private Long roleId;
//	private String roleDescriptiveField;
	private Long version;
	private Date createdAt;
	private String keycloakId;

}
