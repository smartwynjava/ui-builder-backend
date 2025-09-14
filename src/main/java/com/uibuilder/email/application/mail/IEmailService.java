package com.uibuilder.email.application.mail;

import javax.mail.internet.MimeMessage;

import org.springframework.mail.SimpleMailMessage;

public interface IEmailService {
    SimpleMailMessage buildEmail(String email, String subject, String emailText, String from);

    void sendEmail(SimpleMailMessage email);
    
    public MimeMessage buildMimeEmail(String email, String subject, String emailText, String from);
    
    public void sendEmail(MimeMessage email);
}
