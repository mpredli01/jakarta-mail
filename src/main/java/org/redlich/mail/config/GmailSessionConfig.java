package org.redlich.mail.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.mail.MailSessionDefinition;

@MailSessionDefinition(
        name = "java:app/env/mail/GmailSession",
        description = "Jakarta Mail session configured for Gmail SMTP and IMAPS",
        transportProtocol = "smtp",
        storeProtocol = "imaps",
        host = "smtp.gmail.com",
        user = "${ENV=GMAIL_USERNAME}",
        password = "${ENV=GMAIL_APP_PASSWORD}",
        from = "${ENV=GMAIL_USERNAME}",
        properties = {
                "mail.smtp.auth=true",
                "mail.smtp.starttls.enable=true",
                "mail.smtp.starttls.required=true",
                "mail.smtp.port=587",
                "mail.smtp.connectiontimeout=10000",
                "mail.smtp.timeout=10000",
                "mail.smtp.writetimeout=10000",
                "mail.imaps.host=imap.gmail.com",
                "mail.imaps.port=993",
                "mail.imaps.ssl.enable=true"
            }
        )
@ApplicationScoped
public class GmailSessionConfig {
    // This marker bean ensures that @MailSessionDefinition is processed by the container.
    }
