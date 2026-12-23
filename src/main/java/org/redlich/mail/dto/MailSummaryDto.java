package org.redlich.mail.dto;

public record MailSummaryDto(
        long uid,
        int messageNumber,
        String from,
        String subject,
        String receivedDate,
        boolean seen
        ) {
    }