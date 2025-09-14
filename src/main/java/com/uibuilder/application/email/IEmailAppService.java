package com.uibuilder.application.email;

import org.springframework.mail.SimpleMailMessage;

public interface IEmailAppService {

	public void sendEmail(SimpleMailMessage email);
	public SimpleMailMessage buildEmail(String email, String appUrl, String resetCode);
	public SimpleMailMessage buildVerifyRegistrationEmail(String email, String appUrl, String verificationCode);
	
}
