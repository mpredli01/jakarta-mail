package org.redlich.mail.service;

import org.redlich.mail.dto.EmailMessageDto;
import org.redlich.mail.dto.MailSummaryDto;
import org.redlich.mail.dto.SendEmailRequest;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.Transport;
import jakarta.mail.UIDFolder;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.search.OrTerm;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.SubjectTerm;
import jakarta.mail.search.FromStringTerm;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class GmailService {

    public static final String JNDI_MAIL_SESSION = "java:app/env/mail/GmailSession";

    private Session mailSession;

    @PostConstruct
    void init() {
        try {
            InitialContext ctx = new InitialContext();
            this.mailSession = (Session) ctx.lookup(JNDI_MAIL_SESSION);
            }
        catch (NamingException e) {
            throw new IllegalStateException("Failed to look up JNDI mail session: " + JNDI_MAIL_SESSION, e);
            }
        }

    public long sendEmail(SendEmailRequest request) throws MessagingException {
        MimeMessage message = new MimeMessage(mailSession);

        String fromAddress = mailSession.getProperty("mail.from");
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(new InternetAddress(fromAddress));
            }

        addRecipients(message, Message.RecipientType.TO, request.to());
        addRecipients(message, Message.RecipientType.CC, request.cc());
        addRecipients(message, Message.RecipientType.BCC, request.bcc());

        message.setSubject(request.subject(), "UTF-8");
        if (request.html()) {
            message.setContent(request.body(), "text/html; charset=UTF-8");
            }
        else {
            message.setText(request.body(), "UTF-8");
            }

        Transport.send(message);
        return System.currentTimeMillis();
        }

    public List<MailSummaryDto> listInbox(int limit, String query) throws MessagingException {
        try (Store store = openImapsStore();
             Folder inbox = store.getFolder("INBOX")) {
                inbox.open(Folder.READ_ONLY);
                UIDFolder uidFolder = (UIDFolder) inbox;

                Message[] messages;
                if (query != null && !query.isBlank()) {
                    SearchTerm term = new OrTerm(
                        new SubjectTerm(query),
                        new FromStringTerm(query)
                        );
                messages = inbox.search(term);
                    }
                else {
                    messages = inbox.getMessages();
                    }

            return Arrays.stream(messages)
                    .sorted(Comparator.comparingInt(Message::getMessageNumber).reversed())
                    .limit(Math.max(1, Math.min(limit, 100)))
                    .map(msg -> toSummary(msg, uidFolder))
                    .toList();
            }
        }

    public EmailMessageDto getMessageByUid(long uid) throws MessagingException, IOException {
        try (Store store = openImapsStore();
             Folder inbox = store.getFolder("INBOX")) {
            inbox.open(Folder.READ_ONLY);
            UIDFolder uidFolder = (UIDFolder) inbox;
            Message message = uidFolder.getMessageByUID(uid);
            if (message == null) {
                return null;
                }
            return toDetail(message, uidFolder);
            }
        }

    public boolean markRead(long uid, boolean read) throws MessagingException {
        try (Store store = openImapsStore();
             Folder inbox = store.getFolder("INBOX")) {
            inbox.open(Folder.READ_WRITE);
            UIDFolder uidFolder = (UIDFolder) inbox;
            Message message = uidFolder.getMessageByUID(uid);
            if (message == null) {
                return false;
                }
            message.setFlag(Flags.Flag.SEEN, read);
            return true;
            }
        }

    public boolean deleteMessage(long uid) throws MessagingException {
        try (Store store = openImapsStore();
             Folder inbox = store.getFolder("INBOX")) {
            inbox.open(Folder.READ_WRITE);
            UIDFolder uidFolder = (UIDFolder) inbox;
            Message message = uidFolder.getMessageByUID(uid);
            if (message == null) {
                return false;
                }
            message.setFlag(Flags.Flag.DELETED, true);
            inbox.expunge();
            return true;
            }
        }

    private Store openImapsStore() throws MessagingException {
        Store store = mailSession.getStore("imaps");
        String host = mailSession.getProperty("mail.imaps.host");
        String user = mailSession.getProperty("mail.user");
        String password = mailSession.getProperty("mail.password");
        store.connect(host != null ? host : "imap.gmail.com", user, password);
        return store;
        }

    private void addRecipients(MimeMessage message, Message.RecipientType type, List<String> addresses)
            throws MessagingException {
        if (addresses == null || addresses.isEmpty()) {
            return;
            }
        InternetAddress[] parsed = addresses.stream()
                .filter(Objects::nonNull)
                .map(addr -> {
                    try {
                        return new InternetAddress(addr);
                        }
                    catch (MessagingException e) {
                        throw new IllegalArgumentException("Invalid email address: " + addr, e);
                        }
                    })
                .toArray(InternetAddress[]::new);
        message.addRecipients(type, parsed);
        }

    private MailSummaryDto toSummary(Message msg, UIDFolder uidFolder) {
        try {
            return new MailSummaryDto(
                    uidFolder.getUID(msg),
                    msg.getMessageNumber(),
                    formatAddresses(msg.getFrom()),
                    msg.getSubject(),
                    msg.getReceivedDate() != null ? msg.getReceivedDate().toInstant().toString() : null,
                    msg.isSet(Flags.Flag.SEEN)
                    );
            }
        catch (MessagingException e) {
            throw new IllegalStateException("Failed reading message metadata", e);
            }
        }

    private EmailMessageDto toDetail(Message msg, UIDFolder uidFolder) throws MessagingException, IOException {
        BodyExtractor extractor = new BodyExtractor();
        extractBody(msg.getContent(), extractor);

        List<String> toList = msg.getRecipients(Message.RecipientType.TO) == null
                ? List.of()
                : Arrays.stream(msg.getRecipients(Message.RecipientType.TO))
                .map(Address::toString)
                .toList();

        return new EmailMessageDto(
                uidFolder.getUID(msg),
                msg.getMessageNumber(),
                formatAddresses(msg.getFrom()),
                toList,
                msg.getSubject(),
                msg.getSentDate() != null ? msg.getSentDate().toInstant().toString() : null,
                msg.getReceivedDate() != null ? msg.getReceivedDate().toInstant().toString() : null,
                msg.isSet(Flags.Flag.SEEN),
                extractor.text.toString(),
                extractor.html.toString()
                );
        }

    private void extractBody(Object content, BodyExtractor out) throws MessagingException, IOException {
        if (content instanceof String text) {
            out.text.append(text);
            }
        else if (content instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (part.isMimeType("text/plain") && out.text.isEmpty()) {
                    out.text.append(part.getContent().toString());
                    }
                else if (part.isMimeType("text/html") && out.html.isEmpty()) {
                    out.html.append(part.getContent().toString());
                    }
                else {
                    extractBody(part.getContent(), out);
                    }
                }
            }
        }

    private String formatAddresses(Address[] addresses) {
        if (addresses == null || addresses.length == 0) {
            return "";
            }
        List<String> list = new ArrayList<>();
        for (Address a : addresses) {
            list.add(a.toString());
            }
        return String.join(", ", list);
        }

    private static final class BodyExtractor {
        final StringBuilder text = new StringBuilder();
        final StringBuilder html = new StringBuilder();
        }
    }