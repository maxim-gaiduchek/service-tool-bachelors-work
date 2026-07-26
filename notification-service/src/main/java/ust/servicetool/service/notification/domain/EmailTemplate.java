package ust.servicetool.service.notification.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum EmailTemplate {

    SEND_CREDENTIALS("auth/send_credentials", "Створено новий акаунт / New account created"),
    SEND_AUTH_LINK("auth/send_auth_link", "Створено новий акаунт / New account created"),
    SEND_NEW_SERVICE_REQUEST("service-request/send_new_service_request", "Нова заявка на сервіс / New service request"),
    ;

    private final String path;
    private final String subject;
}
