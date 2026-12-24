package ust.servicetool.service.notification.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum EmailTemplate {

    SEND_CREDENTIALS("auth/send_credentials",
            "Створено новий акаунт / New account created"),
    SEND_REGISTRATION_LINK("auth/send_registration_link",
            "Створено новий акаунт / New account created"),
    SEND_PASSWORD_RECOVERY("auth/send_password_recovery",
            "Відновлення пароля / Password recovery"),
    SEND_NEW_SERVICE_REQUEST("service-request/send_new_service_request",
            "Нова сервісна заявка №%s / New service request #%s"),
    SEND_NEW_EMERGENCY_SERVICE_REQUEST("service-request/send_new_service_request",
            "Термінова сервісна заявка №%s / Emergency service request #%s"),
    ;

    private static final String TEXT_TEMPLATE_PREFIX = "text/";

    private final String path;
    private final String subject;

    public String getTextPath() {
        return TEXT_TEMPLATE_PREFIX + path;
    }
}
