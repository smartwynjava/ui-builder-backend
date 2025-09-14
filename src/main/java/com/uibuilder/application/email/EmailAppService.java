package com.uibuilder.application.email;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class EmailAppService implements IEmailAppService {
	
	@Autowired
	private JavaMailSender mailSender;

	@Async
	public void sendEmail(SimpleMailMessage email) {
		mailSender.send(email);
	}
	
	public SimpleMailMessage buildEmail(String email, String appUrl, String resetCode)
	{
		SimpleMailMessage passwordResetEmail = new SimpleMailMessage();
		passwordResetEmail.setTo(email);
		passwordResetEmail.setSubject("Password Reset Request");
		passwordResetEmail.setText("To reset your password, click the link below:\n" + appUrl
				+ "/reset-password?token=" + resetCode);
		 System.out.println("App url " + passwordResetEmail.getText());
		
		return passwordResetEmail;
	}
	
	public SimpleMailMessage buildVerifyRegistrationEmail(String email, String appUrl, String verificationCode)
	{
		SimpleMailMessage registrationEmail = new SimpleMailMessage();
		registrationEmail.setTo(email);
		registrationEmail.setSubject("Account Verfication");
		registrationEmail.setText("To verify your account, click the link below:\n" + appUrl
				+ "/verifyEmail?token=" + verificationCode);
		 System.out.println("App url " + registrationEmail.getText());
		
		return registrationEmail;
	}

}
