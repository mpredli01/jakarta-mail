package org.redlich.mail.exception;

import jakarta.mail.MessagingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class MessagingExceptionMapper implements ExceptionMapper<MessagingException> {

    @Override
    public Response toResponse(MessagingException exception) {
        return Response.status(Response.Status.BAD_GATEWAY)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "error", "MAIL_PROVIDER_ERROR",
                        "message", exception.getMessage()
                    ))
                .build();
        }
    }
