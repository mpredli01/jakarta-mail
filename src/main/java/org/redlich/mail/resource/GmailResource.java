package org.redlich.mail.resource;

import org.redlich.mail.dto.EmailMessageDto;
import org.redlich.mail.dto.MailSummaryDto;
import org.redlich.mail.dto.SendEmailRequest;
import org.redlich.mail.service.GmailService;
import jakarta.inject.Inject;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Path("/gmail/messages")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GmailResource {

    @Inject
    private GmailService gmailService;

    @POST
    public Response send(@Valid SendEmailRequest request) throws MessagingException {
        long dispatchRef = gmailService.sendEmail(request);
        return Response.status(Response.Status.ACCEPTED)
                .entity(Map.of("status", "sent", "dispatchRef", dispatchRef))
                .build();
        }

    @GET
    public List<MailSummaryDto> list(
            @QueryParam("limit") @DefaultValue("20") int limit,
            @QueryParam("q") String query) throws MessagingException {
        return gmailService.listInbox(limit, query);
        }

    @GET
    @Path("/{uid}")
    public Response getByUid(@PathParam("uid") long uid) throws MessagingException, IOException {
        EmailMessageDto dto = gmailService.getMessageByUid(uid);
        if (dto == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
            }
        return Response.ok(dto).build();
        }

    @PATCH
    @Path("/{uid}/read")
    public Response setRead(
            @PathParam("uid") long uid,
            @QueryParam("read") @DefaultValue("true") boolean read) throws MessagingException {
        boolean updated = gmailService.markRead(uid, read);
        return updated
                ? Response.ok(Map.of("uid", uid, "read", read)).build()
                : Response.status(Response.Status.NOT_FOUND).build();
        }

    @DELETE
    @Path("/{uid}")
    public Response delete(@PathParam("uid") long uid) throws MessagingException {
        boolean deleted = gmailService.deleteMessage(uid);
        return deleted
                ? Response.ok(Map.of("uid", uid, "deleted", true)).build()
                : Response.status(Response.Status.NOT_FOUND).build();
        }
    }
