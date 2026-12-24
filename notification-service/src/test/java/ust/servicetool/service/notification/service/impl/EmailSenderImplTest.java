package ust.servicetool.service.notification.service.impl;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import ust.servicetool.service.notification.domain.EmailContent;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailSenderImplTest {

    private static final String FROM = "no-reply@example.com";
    private static final String FROM_NAME = "Service Tool";
    private static final String TO = "recipient@example.com";
    private static final EmailContent CONTENT = new EmailContent("Тема / Subject",
            "<html><body><img src=\"cid:logo\"/>Привіт</body></html>", "Привіт");

    @Mock
    private JavaMailSender mailSender;

    private EmailSenderImpl emailSender;

    @BeforeEach
    void setUp() {
        emailSender = new EmailSenderImpl(mailSender);
        ReflectionTestUtils.setField(emailSender, "from", FROM);
        ReflectionTestUtils.setField(emailSender, "fromName", FROM_NAME);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
    }

    @Test
    void sendEmail_shouldSendHtmlWithPlainTextAlternativeAndInlineLogo() throws Exception {
        emailSender.sendEmail(TO, CONTENT);

        var captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(captor.capture());
        var message = captor.getValue();
        message.saveChanges();

        var sender = (InternetAddress) message.getFrom()[0];
        assertThat(sender.getAddress()).isEqualTo(FROM);
        assertThat(sender.getPersonal()).isEqualTo(FROM_NAME);
        assertThat(message.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(TO);
        assertThat(message.getSubject()).isEqualTo(CONTENT.subject());

        var parts = collectLeafParts(message);

        assertThat(parts)
                .anySatisfy(part -> {
                    assertThat(part.isMimeType("text/plain")).isTrue();
                    assertThat(part.getContent()).isEqualTo(CONTENT.text());
                })
                .anySatisfy(part -> {
                    assertThat(part.isMimeType("text/html")).isTrue();
                    assertThat(part.getContent()).isEqualTo(CONTENT.html());
                })
                .anySatisfy(part -> {
                    assertThat(part.isMimeType("image/png")).isTrue();
                    assertThat(part.getDisposition()).isEqualTo(Part.INLINE);
                });
    }

    @Test
    void sendEmail_shouldPropagateException_whenMailServerFails() {
        doThrow(new MailSendException("SMTP is unavailable")).when(mailSender).send(any(MimeMessage.class));

        assertThatThrownBy(() -> emailSender.sendEmail(TO, CONTENT))
                .isInstanceOf(MailSendException.class);
    }

    private static List<Part> collectLeafParts(Part part) throws Exception {
        var parts = new ArrayList<Part>();
        if (part.getContent() instanceof Multipart multipart) {
            for (var i = 0; i < multipart.getCount(); i++) {
                parts.addAll(collectLeafParts(multipart.getBodyPart(i)));
            }
        } else {
            parts.add(part);
        }
        return parts;
    }
}
