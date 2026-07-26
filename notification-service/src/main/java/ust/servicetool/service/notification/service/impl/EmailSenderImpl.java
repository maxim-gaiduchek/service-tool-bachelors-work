package ust.servicetool.service.notification.service.impl;

import ust.servicetool.service.notification.service.EmailSender;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderImpl implements EmailSender {

    @Value("${spring.mail.username}")
    private String from;

    private static final String LOGO_CONTENT_ID = "logo";
    private static final String LOGO_PATH = "static/ust_banner_ua.jpg";
    private static final String LOGO_CONTENT_TYPE = "image/jpeg";

    private final JavaMailSender mailSender;

    @Override
    public void sendEmail(String to, String subject, String content) {
        try {
            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_RELATED, "UTF-8");
            var logo = new ClassPathResource(LOGO_PATH);
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            helper.addInline(LOGO_CONTENT_ID, logo, LOGO_CONTENT_TYPE);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Error while sending email", e);
        }
    }
}
