package org.redlich.mail.sendmail.resource;

import org.redlich.mail.sendmail.model.EmailResponse;
import org.redlich.mail.sendmail.model.EmailRequest;
import org.redlich.mail.sendmail.service.GmailSender;
import jakarta.mail.MessagingException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/emails")
public class EmailResource {

    private final GmailSender gmailSender = new GmailSender();

    @POST
    @Path("/send")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response sendEmail(EmailRequest request) {
        if (request == null || isBlank(request.getTo()) || isBlank(request.getSubject()) || request.getBody() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new EmailResponse("error", "Fields 'to', 'subject', and 'body' are required."))
                    .build();
            }

        try {
            gmailSender.send(request);
            return Response.ok(new EmailResponse("sent", "Email dispatched to " + request.getTo())).build();
            }
        catch (IllegalStateException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new EmailResponse("error", e.getMessage()))
                    .build();
            }
        catch (MessagingException e) {
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(new EmailResponse("error", "SMTP error while sending email: " + e.getMessage()))
                    .build();
            }
        }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
        }
    }
