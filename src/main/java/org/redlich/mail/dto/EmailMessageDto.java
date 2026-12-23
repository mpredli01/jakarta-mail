package org.redlich.mail.dto;

import java.util.List;

public record EmailMessageDto(
        long uid,
        int messageNumber,
        String from,
        List<String> to,
        String subject,
        String sentDate,
        String receivedDate,
        boolean seen,
        String textBody,
        String htmlBody
        ) {
    }