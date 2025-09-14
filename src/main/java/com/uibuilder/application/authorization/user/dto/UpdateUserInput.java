package com.uibuilder.application.authorization.user.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import org.hibernate.validator.constraints.Length;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter @Setter
public class UpdateUserInput {

	@NotNull(message = "Id Should not be null")
	private Long id;

	private Integer accessFailedCount;
	
	private Long version;

	@Length(max = 64, message = "authenticationSource must be less than 64 characters")
	private String authenticationSource;

	@NotNull(message = "emailAddress Should not be null")
	@Length(max = 256, message = "emailAddress must be less than 256 characters")
	@Pattern(regexp = "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?", message = "Email Address should be valid")
//	@Email(message = "Email Address should be valid ")
	private String emailAddress;

	@Length(max = 328, message = "emailConfirmationCode must be less than 328 characters")
	private String emailConfirmationCode;

	@NotNull(message = "firstName Should not be null")
	@Length(max = 32, message = "firstName must be less than 32 characters")
	private String firstName;
	
	@Length(max = 39, message = "Github username must be less than 39 characters")
	private String githubUsername;

	@Length(max = 255, message = "Gitlab username must be less than 255 characters")
	private String gitlabUsername;

	private Boolean isEmailConfirmed;

	private Boolean isLockoutEnabled;

	@Length(max = 255, message = "isPhoneNumberConfirmed must be less than 255 characters")
	private String isPhoneNumberConfirmed;

	private Date lastLoginTime;

	@NotNull(message = "lastName Should not be null")
	@Length(max = 32, message = "lastName must be less than 32 characters")
	private String lastName;

	private Date lockoutEndDateUtc;

	@NotNull(message = "isActive Should not be null")
	private Boolean isActive;

	private String password;

//	@Length(max = 328, message = "passwordResetCode must be less than 328 characters")
//	private String passwordResetCode;

	@Length(max = 32, message = "phoneNumber must be less than 32 characters")
	private String phoneNumber;

	private Long profilePictureId;

	private Boolean twoFactorEnabled;

	@NotNull(message = "userName Should not be null")
	@Length(max = 32, message = "userName must be less than 32 characters")
	private String userName;

	private String keycloakId;

	private Long tenantId;
    private Date createdAt;
//	@NotNull(message = "roleId Should not be null")
//	private Long roleId;

}
