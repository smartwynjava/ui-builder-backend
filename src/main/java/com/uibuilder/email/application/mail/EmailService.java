package com.uibuilder.email.application.mail;

import com.uibuilder.commons.logging.LoggingHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService implements IEmailService {

    @Autowired
    public JavaMailSender emailSender;

    @Autowired
    public LoggingHelper logHelper;

    @Async
    public void sendEmail(SimpleMailMessage email) {
        try {
            emailSender.send(email);
        } catch (Exception e) {
            logHelper.getLogger().error(e.getMessage());
        }
    }

    @Async
    public void sendEmail(MimeMessage email) {
    	try {
    		emailSender.send(email);
    	} catch (Exception e) {
    		logHelper.getLogger().error(e.getMessage());
    	}
    }

    public SimpleMailMessage buildEmail(String email, String subject, String emailText, String from) {
        SimpleMailMessage emailMessage = new SimpleMailMessage();
        emailMessage.setTo(email);
        emailMessage.setSubject(subject);
        emailMessage.setText(emailText);
        emailMessage.setFrom(from);

        return emailMessage;
    }

    public MimeMessage buildMimeEmail(String email, String subject, String emailText, String from) {
    	MimeMessage mimeMessage = emailSender.createMimeMessage();
    	MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
    	try {
			helper.setTo(email);
			helper.setSubject(subject);
	    	helper.setText(emailText, true);
	    	helper.setFrom(from);
	    	
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

    	return mimeMessage;
    }
}
