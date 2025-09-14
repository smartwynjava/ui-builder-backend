package com.uibuilder.application.authorization.tokenverification.dto;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FindByUserIdTokenVerificationOutput {
	
	private String token;
	private Date expirationTime;
	private String tokenType;
    private Long userId;

}
