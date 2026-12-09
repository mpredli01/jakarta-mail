package org.redlich.mail.sendmail.service;

import org.redlich.mail.sendmail.model.EmailRequest;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class GmailSender {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SMTP_TIMEOUT = "10000";

    private final String username;
    private final String appPassword;

    public GmailSender() {
        this.username = System.getenv("GMAIL_USERNAME");
        this.appPassword = System.getenv("GMAIL_APP_PASSWORD");
        }

    public void send(EmailRequest request) throws MessagingException {
        if (username == null || username.isBlank() || appPassword == null || appPassword.isBlank()) {
            throw new IllegalStateException("GMAIL_USERNAME and GMAIL_APP_PASSWORD environment variables must be set.");
            }

        final Properties properties = getProperties();

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
                }
            });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(request.getTo()));
        message.setSubject(request.getSubject());

        if (request.isHtml()) {
            message.setContent(request.getBody(), "text/html; charset=utf-8");
            }
        else {
            message.setText(request.getBody());
            }

        Transport.send(message);
        }

        private static Properties getProperties() {
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.starttls.required", "true");
            properties.put("mail.smtp.host", SMTP_HOST);
            properties.put("mail.smtp.port", SMTP_PORT);
            properties.put("mail.smtp.ssl.trust", SMTP_HOST);
            properties.put("mail.smtp.connectiontimeout", SMTP_TIMEOUT);
            properties.put("mail.smtp.timeout", SMTP_TIMEOUT);
            properties.put("mail.smtp.writetimeout", SMTP_TIMEOUT);
            return properties;
            }
    }
