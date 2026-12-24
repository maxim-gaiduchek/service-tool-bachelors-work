package ust.servicetool.service.notification.service.impl;

import ust.servicetool.service.notification.domain.EmailContent;
import ust.servicetool.service.notification.service.EmailSender;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderImpl implements EmailSender {

    @Value("${spring.mail.username}")
    private String from;
    @Value("${notification.mail.from-name}")
    private String fromName;

    private static final String LOGO_CONTENT_ID = "logo";
    private static final String LOGO_PATH = "static/banner-light.png";
    private static final String LOGO_CONTENT_TYPE = "image/png";

    private final JavaMailSender mailSender;

    @Override
    public void sendEmail(String to, EmailContent content) {
        var message = mailSender.createMimeMessage();
        try {
            var helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, "UTF-8");
            helper.setFrom(from, fromName);
            helper.setTo(to);
            helper.setSubject(content.subject());
            helper.setText(content.text(), content.html());
            helper.addInline(LOGO_CONTENT_ID, new ClassPathResource(LOGO_PATH), LOGO_CONTENT_TYPE);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new MailPreparationException("Email message cannot be prepared", e);
        }
        mailSender.send(message);
    }
}
