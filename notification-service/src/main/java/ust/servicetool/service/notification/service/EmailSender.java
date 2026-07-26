package ust.servicetool.service.notification.service;

public interface EmailSender {

    void sendEmail(String to, String subject, String content);
}
