package ust.servicetool.service.notification.service;

import ust.servicetool.service.notification.domain.EmailContent;

public interface EmailSender {

    void sendEmail(String to, EmailContent content);
}
