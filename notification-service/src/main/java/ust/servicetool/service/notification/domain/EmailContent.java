package ust.servicetool.service.notification.domain;

public record EmailContent(
        String subject,
        String html,
        String text
) {
}
