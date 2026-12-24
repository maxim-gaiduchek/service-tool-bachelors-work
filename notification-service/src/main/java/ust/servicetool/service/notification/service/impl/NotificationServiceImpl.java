package ust.servicetool.service.notification.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.notification.domain.EmailTemplate;
import ust.servicetool.service.notification.service.EmailSender;
import ust.servicetool.service.notification.service.NotificationService;
import ust.servicetool.service.notification.service.TemplateService;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final String LOGIN_LINK_TEMPLATE = "%s/login";
    private static final String REGISTRATION_LINK_TEMPLATE = "%s/registration?t=%s";
    private static final String PASSWORD_RESET_LINK_TEMPLATE = "%s/password-recovery/reset?t=%s";
    private static final String SERVICE_REQUEST_LINK_TEMPLATE = "%s/service/requests/%s";

    @Value("${service.domain-url}")
    private String domain;

    private final EmailSender emailSender;
    private final TemplateService templateService;

    @PostConstruct
    private void init() {
        while (domain.endsWith("/")) {
            domain = domain.substring(0, domain.length() - 1);
        }
    }

    @Override
    public void sendCredentials(SendCredentialsEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_CREDENTIALS)
                .var("login", requestDto.getLogin())
                .var("password", requestDto.getPassword())
                .var("loginUrl", LOGIN_LINK_TEMPLATE.formatted(domain))
                .build();
        emailSender.sendEmail(requestDto.getTo(), content);
    }

    @Override
    public void sendRegistrationLink(SendRegistrationLinkEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_REGISTRATION_LINK)
                .var("activationUrl", REGISTRATION_LINK_TEMPLATE.formatted(domain, requestDto.getToken()))
                .var("validityDays", requestDto.getValidityDays())
                .build();
        emailSender.sendEmail(requestDto.getTo(), content);
    }

    @Override
    public void sendPasswordRecovery(SendPasswordRecoveryEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_PASSWORD_RECOVERY)
                .var("passwordRecoveryUrl", PASSWORD_RESET_LINK_TEMPLATE.formatted(domain, requestDto.getToken()))
                .var("validityDays", requestDto.getValidityDays())
                .build();
        emailSender.sendEmail(requestDto.getTo(), content);
    }

    @Override
    public void sendNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto) {
        var serviceRequestId = requestDto.getServiceRequestId();
        var emergency = Boolean.TRUE.equals(requestDto.getEmergency());
        var emailTemplate = emergency
                ? EmailTemplate.SEND_NEW_EMERGENCY_SERVICE_REQUEST
                : EmailTemplate.SEND_NEW_SERVICE_REQUEST;
        var requestTypeNames = requestDto.getRequestTypeNames();
        var content = templateService.templateBuilder(emailTemplate)
                .subjectArgs(serviceRequestId, serviceRequestId)
                .var("serviceRequestId", serviceRequestId)
                .var("serviceRequestUrl", SERVICE_REQUEST_LINK_TEMPLATE.formatted(domain, serviceRequestId))
                .var("emergency", emergency)
                .var("requestTypeNameUa", fetchTranslation(requestTypeNames, LanguageCode.UA))
                .var("requestTypeNameEn", fetchTranslation(requestTypeNames, LanguageCode.EN))
                .var("companyName", requestDto.getCompanyName())
                .var("units", requestDto.getUnits())
                .var("preferredExecutionDate", requestDto.getPreferredExecutionDate())
                .var("preferredExecutionTime", requestDto.getPreferredExecutionTime())
                .build();
        emailSender.sendEmail(requestDto.getTo(), content);
    }

    private String fetchTranslation(Map<LanguageCode, String> translations, LanguageCode languageCode) {
        return Stream.of(languageCode, LanguageCode.EN, LanguageCode.UA, LanguageCode.CZ)
                .map(translations::get)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }
}
